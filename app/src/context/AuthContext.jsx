import { createContext, useCallback, useContext, useMemo, useState } from 'react'
import { auth } from '../api/recursos'

const CHAVE = 'manutencao.usuario'
const AuthContext = createContext(null)

function lerUsuario() {
  try {
    const bruto = localStorage.getItem(CHAVE)
    return bruto ? JSON.parse(bruto) : null
  } catch {
    return null
  }
}

function salvarUsuario(usuario) {
  try {
    if (usuario) localStorage.setItem(CHAVE, JSON.stringify(usuario))
    else localStorage.removeItem(CHAVE)
  } catch {
    // navegação privada sem storage: o app funciona enquanto a aba estiver aberta
  }
}

/**
 * Login de identificação: a API confere e-mail e senha e devolve o usuário (id, nome, perfil).
 * O app guarda esse usuário no aparelho para saber quem está usando: ele define o menu,
 * o solicitante das manutenções, o operador das horas e as notificações mostradas.
 */
export function AuthProvider({ children }) {
  const [usuario, setUsuario] = useState(lerUsuario)

  const entrar = useCallback(async (email, senha) => {
    const dados = await auth.login(email, senha)
    salvarUsuario(dados)
    setUsuario(dados)
    return dados
  }, [])

  const sair = useCallback(() => {
    salvarUsuario(null)
    setUsuario(null)
    // apaga as consultas guardadas para uso offline (outro usuário pode entrar neste aparelho)
    globalThis.caches?.delete('api-dados').catch(() => {})
  }, [])

  const valor = useMemo(
    () => ({
      usuario,
      logado: Boolean(usuario),
      gestor: usuario?.perfil === 'GESTOR',
      mecanico: usuario?.perfil === 'MECANICO',
      operador: usuario?.perfil === 'OPERADOR',
      entrar,
      sair
    }),
    [usuario, entrar, sair]
  )

  return <AuthContext.Provider value={valor}>{children}</AuthContext.Provider>
}

export function useAuth() {
  const ctx = useContext(AuthContext)
  if (!ctx) throw new Error('useAuth precisa estar dentro de <AuthProvider>')
  return ctx
}
