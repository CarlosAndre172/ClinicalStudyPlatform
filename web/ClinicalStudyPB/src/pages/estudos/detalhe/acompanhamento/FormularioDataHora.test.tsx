import { fireEvent, render, screen, within } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { describe, expect, it, vi } from 'vitest'
import { FormularioDataHora } from './FormularioDataHora'

const conflito = 'Conflito com «Triagem» do estudo «Estudo X» (31/12/2026 23:00 – 01/01/2027 00:30). Escolha outro horário.'

function propriedades() {
  return {
    titulo: 'Agendar Retorno',
    dataInicial: '2026-12-30',
    horaInicial: '09:00',
    duracaoMinutos: 90,
    janela: { inicio: '2026-12-29', fim: '2027-01-02' },
    rotuloSalvar: 'Salvar',
    enviando: false,
    onSalvar: vi.fn(),
    onCancelar: vi.fn(),
    onAlterarHorario: vi.fn(),
  }
}

describe('FormularioDataHora (RQ-T183-10)', () => {
  it('mantém os valores durante o envio e após o conflito, anuncia o erro e permite nova tentativa', async () => {
    const props = propriedades()
    const { rerender } = render(<FormularioDataHora {...props} />)
    const form = screen.getByRole('form', { name: props.titulo })
    const data = within(form).getByLabelText('Data')
    const hora = within(form).getByLabelText('Hora')

    fireEvent.change(data, { target: { value: '2026-12-31' } })
    fireEvent.change(hora, { target: { value: '23:15' } })
    expect(within(form).getByText('Término previsto: 01/01/2027 00:45 · Duração: 1 h 30 min')).toBeInTheDocument()

    await userEvent.click(within(form).getByRole('button', { name: 'Salvar' }))
    expect(props.onSalvar).toHaveBeenCalledTimes(1)
    expect(props.onSalvar).toHaveBeenCalledWith('2026-12-31T23:15')

    rerender(<FormularioDataHora {...props} enviando />)
    expect(data).toBeDisabled()
    expect(hora).toBeDisabled()
    expect(within(form).getByRole('button', { name: 'Salvando…' })).toBeDisabled()
    expect(within(form).getByRole('button', { name: 'Cancelar' })).toBeDisabled()

    rerender(<FormularioDataHora {...props} erroConflito={conflito} />)
    const alerta = within(form).getByRole('alert')
    expect(alerta).toHaveTextContent(conflito)
    expect(data).toHaveValue('2026-12-31')
    expect(hora).toHaveValue('23:15')
    expect(data).toBeEnabled()
    expect(hora).toBeEnabled()
    expect(hora).toHaveFocus()
    for (const campo of [data, hora]) {
      expect(campo).toHaveAttribute('aria-invalid', 'true')
      expect(campo).toHaveAttribute('aria-describedby', alerta.id)
    }

    props.onAlterarHorario.mockClear()
    fireEvent.change(hora, { target: { value: '21:30' } })
    expect(props.onAlterarHorario).toHaveBeenCalledTimes(1)
    // O componente pai limpa o erro quando o usuário altera um dos campos.
    rerender(<FormularioDataHora {...props} />)
    expect(within(form).queryByRole('alert')).not.toBeInTheDocument()
    expect(data).not.toHaveAttribute('aria-invalid')
    expect(hora).not.toHaveAttribute('aria-invalid')
    expect(data).not.toHaveAttribute('aria-describedby')
    expect(hora).not.toHaveAttribute('aria-describedby')
    expect(within(form).getByText('Término previsto: 31/12/2026 23:00 · Duração: 1 h 30 min')).toBeInTheDocument()

    await userEvent.click(within(form).getByRole('button', { name: 'Salvar' }))
    expect(props.onSalvar).toHaveBeenCalledTimes(2)
    expect(props.onSalvar).toHaveBeenLastCalledWith('2026-12-31T21:30')
    expect(props.onCancelar).not.toHaveBeenCalled()
  })

  it('ao corrigir somente a data, preserva a hora e atualiza o término previsto', async () => {
    const props = propriedades()
    const { rerender } = render(<FormularioDataHora {...props} erroConflito={conflito} />)
    const form = screen.getByRole('form', { name: props.titulo })
    const data = within(form).getByLabelText('Data')
    const hora = within(form).getByLabelText('Hora')

    fireEvent.change(data, { target: { value: '2027-01-01' } })
    expect(props.onAlterarHorario).toHaveBeenCalledTimes(1)
    rerender(<FormularioDataHora {...props} />)
    expect(data).toHaveValue('2027-01-01')
    expect(hora).toHaveValue('09:00')
    expect(within(form).queryByRole('alert')).not.toBeInTheDocument()
    expect(within(form).getByText('Término previsto: 01/01/2027 10:30 · Duração: 1 h 30 min')).toBeInTheDocument()

    await userEvent.click(within(form).getByRole('button', { name: 'Salvar' }))
    expect(props.onSalvar).toHaveBeenCalledTimes(1)
    expect(props.onSalvar).toHaveBeenCalledWith('2027-01-01T09:00')
  })
})
