import { podeUsarOApp } from '@/api/cliente';

describe('podeUsarOApp (RF31, T175, RQ-T175-08)', () => {
  it('aceita o perfil PARTICIPANTE mesmo sem vínculo listado (conta recém-criada)', () => {
    expect(podeUsarOApp({ perfil: 'PARTICIPANTE' })).toBe(true);
    expect(podeUsarOApp({ perfil: 'PARTICIPANTE', vinculos: [] })).toBe(true);
  });

  it('aceita qualquer conta com um vínculo PARTICIPANTE', () => {
    expect(
      podeUsarOApp({ perfil: 'PESQUISADOR', vinculos: [{ estudoId: 'b', estudoTitulo: 'B', papel: 'PARTICIPANTE' }] }),
    ).toBe(true);
  });

  it('recusa quem não tem nenhum dos dois', () => {
    expect(podeUsarOApp({ perfil: 'COORDENADOR', vinculos: [] })).toBe(false);
    expect(podeUsarOApp({ perfil: 'ADMINISTRADOR' })).toBe(false);
    expect(
      podeUsarOApp({ perfil: 'PESQUISADOR', vinculos: [{ estudoId: 'a', estudoTitulo: 'A', papel: 'PESQUISADOR' }] }),
    ).toBe(false);
  });
});
