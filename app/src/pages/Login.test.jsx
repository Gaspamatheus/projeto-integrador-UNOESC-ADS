import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest'
import { render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { MemoryRouter, Route, Routes } from 'react-router-dom'
import { AuthProvider } from '../context/AuthContext'
import Login from './Login'

function montar() {
  render(
    <MemoryRouter initialEntries={['/login']} future={{ v7_startTransition: true, v7_relativeSplatPath: true }}>
      <AuthProvider>
        <Routes>
          <Route path="/login" element={<Login />} />
          <Route path="/" element={<p>Tela inicial</p>} />
        </Routes>
      </AuthProvider>
    </MemoryRouter>
  )
}

const json = (status, corpo) =>
  Promise.resolve(new Response(JSON.stringify(corpo), { status, headers: { 'Content-Type': 'application/json' } }))

describe('tela de login', () => {
  beforeEach(() => {
    localStorage.clear()
    vi.stubGlobal('fetch', vi.fn())
  })
  afterEach(() => vi.unstubAllGlobals())

  it('mostra a mensagem da API com senha errada', async () => {
    fetch.mockReturnValue(json(401, { status: 401, mensagem: 'E-mail ou senha inválidos' }))
    montar()
    await userEvent.type(screen.getByLabelText('E-mail'), 'carla.mendes@fazenda.com')
    await userEvent.type(screen.getByLabelText('Senha'), 'errada')
    await userEvent.click(screen.getByRole('button', { name: 'Entrar' }))
    expect(await screen.findByRole('alert')).toHaveTextContent('E-mail ou senha inválidos')
    expect(localStorage.getItem('manutencao.usuario')).toBeNull()
  })

  it('entra, guarda o usuário no aparelho e vai para a tela inicial', async () => {
    fetch.mockReturnValue(json(200, { id: 1, nome: 'Carla Mendes', email: 'carla.mendes@fazenda.com', perfil: 'GESTOR', ativo: true }))
    montar()
    await userEvent.type(screen.getByLabelText('E-mail'), ' carla.mendes@fazenda.com ')
    await userEvent.type(screen.getByLabelText('Senha'), 'gestor123')
    await userEvent.click(screen.getByRole('button', { name: 'Entrar' }))

    expect(await screen.findByText('Tela inicial')).toBeInTheDocument()
    const [url, opcoes] = fetch.mock.calls[0]
    expect(url).toBe('/api/auth/login')
    expect(JSON.parse(opcoes.body)).toEqual({ email: 'carla.mendes@fazenda.com', senha: 'gestor123' })
    expect(JSON.parse(localStorage.getItem('manutencao.usuario')).perfil).toBe('GESTOR')
  })

  it('conta de exemplo preenche e-mail e senha', async () => {
    montar()
    await userEvent.click(screen.getByText('Contas de exemplo'))
    await userEvent.click(screen.getByRole('button', { name: /Operador/ }))
    expect(screen.getByLabelText('E-mail')).toHaveValue('ana.souza@fazenda.com')
    expect(screen.getByLabelText('Senha')).toHaveValue('operador123')
  })
})
