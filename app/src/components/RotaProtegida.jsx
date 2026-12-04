import { Navigate, Outlet, useLocation } from 'react-router-dom'
import { useAuth } from '../context/AuthContext'

/**
 * Só deixa passar quem entrou no app. Com `perfis`, só os perfis da lista
 * (ex.: ['GESTOR']); os demais voltam para a tela inicial.
 */
export default function RotaProtegida({ perfis }) {
  const { logado, usuario } = useAuth()
  const local = useLocation()
  if (!logado) return <Navigate to="/login" replace state={{ de: local.pathname + local.search }} />
  if (perfis && !perfis.includes(usuario.perfil)) return <Navigate to="/" replace />
  return <Outlet />
}
