// Execute na pasta web/ClinicalStudyPB, com o backend atualizado rodando.
const { createRequire } = require('node:module');
const { resolve, join } = require('node:path');
const { mkdirSync } = require('node:fs');
const { chromium } = createRequire(resolve('package.json'))('@playwright/test');

const API = (process.env.API_URL || 'http://localhost:8081').replace(/\/$/, '');
const SAIDA = resolve('../../docs/imagens/sprint5');
const NOMES = [
  't181-swagger-agenda.png',
  't181-swagger-conflito-409.png',
  't181-swagger-duracao-400.png',
];

const caminhoAgendamento = '/api/participacoes/{participacaoId}/visitas-agendadas';
const caminhoVisita = '/api/estudos/{estudoId}/visitas';

function exigir(condicao, mensagem) {
  if (!condicao) throw new Error(mensagem);
}

async function validarContrato(pagina) {
  const resposta = await pagina.request.get(API + '/v3/api-docs');
  exigir(resposta.ok(), 'Não foi possível ler /v3/api-docs. Confira o backend.');
  const api = await resposta.json();
  const agenda = api.components?.schemas?.AgendaItemResponse?.properties;
  exigir(agenda?.duracaoMinutos?.type === 'integer', 'AgendaItemResponse não tem duração inteira.');
  exigir(agenda?.dataHoraTermino?.format === 'date-time', 'AgendaItemResponse não tem término date-time.');
  const conflito = api.paths?.[caminhoAgendamento]?.post?.responses?.['409'];
  const exemplo = conflito?.content?.['application/json']?.examples?.CONFLITO_DE_HORARIO?.value;
  const erro = typeof exemplo === 'string' ? JSON.parse(exemplo) : exemplo;
  exigir(erro?.codigoRegra === 'CONFLITO_DE_HORARIO', 'Exemplo do conflito não encontrado.');
  for (const campo of ['visitaAgendadaId', 'visitaNome', 'estudoTitulo', 'dataHora', 'dataHoraTermino']) {
    exigir(erro.detalhes?.[campo] != null, 'Exemplo de conflito sem ' + campo);
  }
  exigir(api.paths?.[caminhoVisita]?.post?.responses?.['400']?.description?.includes('DURACAO_INVALIDA'),
    'Resposta 400 não documenta DURACAO_INVALIDA.');
}

async function capturar(locator, nome) {
  await locator.scrollIntoViewIfNeeded();
  await locator.screenshot({ path: join(SAIDA, nome), animations: 'disabled' });
  console.log('Salva: ' + join(SAIDA, nome));
}

async function abrirOperacao(pagina, caminho) {
  const blocos = pagina.locator('.opblock.opblock-post');
  let bloco = blocos.filter({ has: pagina.locator('[data-path="' + caminho + '"]') });
  if (await bloco.count() !== 1) {
    bloco = blocos.filter({ has: pagina.getByText(caminho, { exact: true }) });
  }
  exigir(await bloco.count() === 1, 'Operação POST não localizada: ' + caminho);
  if (!(await bloco.locator('.responses-wrapper').isVisible())) {
    await bloco.locator('.opblock-summary').click();
  }
  await bloco.locator('.responses-wrapper').waitFor();
  return bloco;
}

function resposta(bloco, codigo) {
  return bloco.locator('tr.response').filter({
    has: bloco.page().locator('.response-col_status').filter({ hasText: new RegExp('^' + codigo + '$') }),
  });
}

(async () => {
  let browser;
  try {
    mkdirSync(SAIDA, { recursive: true });
    browser = await chromium.launch({ headless: true });
    const pagina = await browser.newPage({ viewport: { width: 1440, height: 1000 }, deviceScaleFactor: 1.4 });
    pagina.setDefaultTimeout(20000);
    await validarContrato(pagina);
    await pagina.goto(API + '/swagger-ui/index.html', { waitUntil: 'domcontentloaded' });
    await pagina.locator('.swagger-ui .opblock').first().waitFor();

    // 1. Schema retornado pela agenda.
    const schemas = pagina.locator('section.models');
    await schemas.waitFor();
    let titulo = schemas.getByText('AgendaItemResponse', { exact: true }).first();
    if (!(await titulo.isVisible())) {
      await schemas.locator('h4').first().click();
    }
    await titulo.waitFor();
    // OpenAPI 3.1 pode renderizar os schemas sem a classe model-container.
    // Localiza o menor painel que contém o título e ambos os campos, pelo DOM real.
    const marcarModelo = (elemento) => {
      for (let pai = elemento; pai && !pai.matches('section.models'); pai = pai.parentElement) {
        const texto = pai.innerText ?? '';
        if (texto.includes('AgendaItemResponse')
            && texto.includes('duracaoMinutos')
            && texto.includes('dataHoraTermino')) {
          pai.setAttribute('data-t181-evidencia', 'agenda');
          return true;
        }
      }
      return false;
    };
    if (!(await titulo.evaluate(marcarModelo))) {
      await titulo.click();
    }
    const limite = Date.now() + 15000;
    while (!(await titulo.evaluate(marcarModelo))) {
      exigir(Date.now() < limite, 'O painel AgendaItemResponse não mostrou duração e término.');
      await new Promise((esperar) => setTimeout(esperar, 200));
    }
    const modelo = pagina.locator('[data-t181-evidencia="agenda"]');
    await modelo.waitFor();
    await capturar(modelo, NOMES[0]);

    // 2. Exemplo 409 da operação de agendamento.
    const agendamento = await abrirOperacao(pagina, caminhoAgendamento);
    const conflito = resposta(agendamento, 409);
    await conflito.waitFor();
    const exemplo = conflito.locator('pre').filter({ hasText: 'CONFLITO_DE_HORARIO' }).first();
    await exemplo.waitFor();
    exigir((await exemplo.innerText()).includes('dataHoraTermino'), 'Exemplo do Swagger não contém o término.');
    await capturar(conflito, NOMES[1]);

    // 3. Resposta de duração inválida no cadastro da visita prevista.
    const visitas = await abrirOperacao(pagina, caminhoVisita);
    const invalida = resposta(visitas, 400);
    await invalida.waitFor();
    exigir((await invalida.innerText()).includes('DURACAO_INVALIDA'), 'Swagger não mostra DURACAO_INVALIDA.');
    await capturar(invalida, NOMES[2]);
    console.log('Concluído: três evidências do Swagger.');
  } catch (erro) {
    console.error('Não foi possível concluir a captura:', erro.message);
    process.exitCode = 1;
  } finally {
    if (browser) await browser.close();
  }
})();
