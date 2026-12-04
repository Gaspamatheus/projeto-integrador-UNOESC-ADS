import { useState } from 'react'
import { Navigate, useLocation, useNavigate } from 'react-router-dom'
import { useAuth } from '../context/AuthContext'

// Usuários criados pela carga de dados de exemplo da API (app.dados-exemplo=true).
const CONTAS_EXEMPLO = [
  { perfil: 'Gestor', nome: 'Carla Mendes', email: 'carla.mendes@fazenda.com', senha: 'gestor123' },
  { perfil: 'Mecânico', nome: 'Fernanda Rocha', email: 'fernanda.rocha@fazenda.com', senha: 'mecanico123' },
  { perfil: 'Operador', nome: 'Ana Souza', email: 'ana.souza@fazenda.com', senha: 'operador123' }
]

export default function Login() {
  const { entrar, logado } = useAuth()
  const navegar = useNavigate()
  const local = useLocation()
  const [form, setForm] = useState({ email: '', senha: '' })
  const [erro, setErro] = useState(null)
  const [enviando, setEnviando] = useState(false)

  if (logado) return <Navigate to="/" replace />

  async function enviar(e) {
    e.preventDefault()
    setErro(null)
    setEnviando(true)
    try {
      await entrar(form.email.trim(), form.senha)
      navegar(local.state?.de || '/', { replace: true })
    } catch (err) {
      setErro(err.message)
      setEnviando(false)
    }
  }

  const mudar = (e) => setForm({ ...form, [e.target.name]: e.target.value })

  return (
    <div className="login">
      <div className="login-cartao">
        <div className="login-marca">
          <img src="/icone.svg" alt="" width="56" height="56" />
          <h1>Manutenção de Máquinas</h1>
          <p>Manutenções, equipamentos, peças e horas da frota agrícola</p>
        </div>

        <form onSubmit={enviar} noValidate>
          <div className="campo">
            <label htmlFor="email">E-mail</label>
            <input
              id="email"
              name="email"
              type="email"
              inputMode="email"
              autoComplete="username"
              autoCapitalize="none"
              value={form.email}
              onChange={mudar}
              required
            />
          </div>
          <div className="campo">
            <label htmlFor="senha">Senha</label>
            <input
              id="senha"
              name="senha"
              type="password"
              autoComplete="current-password"
              value={form.senha}
              onChange={mudar}
              required
            />
          </div>

          {erro && (
            <div className="alerta alerta-erro" role="alert">
              {erro}
            </div>
          )}

          <button className="btn btn-primario btn-bloco" disabled={enviando || !form.email || !form.senha}>
            {enviando ? 'Entrando...' : 'Entrar'}
          </button>
        </form>

        <details className="contas-exemplo">
          <summary>Contas de exemplo</summary>
          <p>Criadas pela carga de dados de demonstração da API. Toque em uma para preencher.</p>
          <ul>
            {CONTAS_EXEMPLO.map((c) => (
              <li key={c.email}>
                <button type="button" className="btn btn-pequeno btn-bloco" onClick={() => setForm({ email: c.email, senha: c.senha })}>
                  <strong>{c.perfil}</strong>&nbsp;· {c.nome}
                </button>
              </li>
            ))}
          </ul>
        </details>
      </div>
    </div>
  )
}
