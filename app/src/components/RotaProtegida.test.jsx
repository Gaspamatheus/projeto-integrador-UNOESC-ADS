import { beforeEach, describe, expect, it } from 'vitest'
import { render, screen } from '@testing-library/react'
import { MemoryRouter, Route, Routes } from 'react-router-dom'
import { AuthProvider } from '../context/AuthContext'
import RotaProtegida from './RotaProtegida'
import { menuDo } from './menus'

function entrarComo(perfil) {
  localStorage.setItem('manutencao.usuario', JSON.stringify({ id: 1, nome: 'Teste', perfil }))
}

function montar(caminho) {
  render(
    <MemoryRouter initialEntries={[caminho]} future={{ v7_startTransition: true, v7_relativeSplatPath: true }}>
      <AuthProvider>
        <Routes>
          <Route path="/login" element={<p>Login</p>} />
          <Route element={<RotaProtegida />}>
            <Route path="/" element={<p>Início</p>} />
            <Route element={<RotaProtegida perfis={['GESTOR']} />}>
              <Route path="/relatorio" element={<p>Relatório</p>} />
            </Route>
          </Route>
        </Routes>
      </AuthProvider>
    </MemoryRouter>
  )
}

describe('rotas protegidas e menu por perfil', () => {
  beforeEach(() => localStorage.clear())

  it('manda para o login quem não entrou', () => {
    montar('/relatorio')
    expect(screen.getByText('Login')).toBeInTheDocument()
  })

  it('operador não abre o relatório e volta para o início', () => {
    entrarComo('OPERADOR')
    montar('/relatorio')
    expect(screen.getByText('Início')).toBeInTheDocument()
  })

  it('gestor abre o relatório', () => {
    entrarComo('GESTOR')
    montar('/relatorio')
    expect(screen.getByText('Relatório')).toBeInTheDocument()
  })

  it('cada perfil tem o seu menu', () => {
    const rotulos = (perfil) => menuDo(perfil).map((i) => i.rotulo)
    expect(rotulos('GESTOR')).toEqual(expect.arrayContaining(['Manutenções', 'Pessoas', 'Relatório', 'Peças', 'Horas']))
    expect(rotulos('MECANICO')).toEqual(['Início', 'Manutenções', 'Equipamentos', 'Peças', 'Avisos'])
    expect(rotulos('OPERADOR')).toEqual(['Início', 'Solicitações', 'Horas', 'Equipamentos', 'Avisos'])
    // no celular cabem 5 itens: o que passa disso fica na tela "Mais"
    expect(menuDo('GESTOR').filter((i) => !i.extra)).toHaveLength(4)
  })
})
