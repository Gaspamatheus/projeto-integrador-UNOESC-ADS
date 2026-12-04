import { Navigate, Route, Routes } from 'react-router-dom'
import Layout from './components/Layout'
import RotaProtegida from './components/RotaProtegida'
import Login from './pages/Login'
import Inicio from './pages/Inicio'
import Manutencoes from './pages/Manutencoes'
import ManutencaoDetalhe from './pages/ManutencaoDetalhe'
import ManutencaoForm from './pages/ManutencaoForm'
import Equipamentos from './pages/Equipamentos'
import EquipamentoDetalhe from './pages/EquipamentoDetalhe'
import EquipamentoForm from './pages/EquipamentoForm'
import Pecas from './pages/Pecas'
import PecaForm from './pages/PecaForm'
import Horas from './pages/Horas'
import HorasForm from './pages/HorasForm'
import Pessoas from './pages/Pessoas'
import PessoaForm from './pages/PessoaForm'
import Notificacoes from './pages/Notificacoes'
import Relatorio from './pages/Relatorio'
import Pendencias from './pages/Pendencias'
import Mais from './pages/Mais'

const GESTOR = ['GESTOR']

/**
 * Rotas do app. As rotas têm no máximo 3 partes (ex.: /pessoas/operadores/5) porque é o que o
 * FrontendController do Spring encaminha para o index.html quando a página é recarregada.
 */
export default function App() {
  return (
    <Routes>
      <Route path="/login" element={<Login />} />
      <Route element={<RotaProtegida />}>
        <Route element={<Layout />}>
          <Route path="/" element={<Inicio />} />
          <Route path="/manutencoes" element={<Manutencoes />} />
          <Route path="/manutencoes/nova" element={<ManutencaoForm />} />
          <Route path="/manutencoes/:id" element={<ManutencaoDetalhe />} />
          <Route path="/equipamentos" element={<Equipamentos />} />
          <Route path="/equipamentos/:id" element={<EquipamentoDetalhe />} />
          <Route path="/notificacoes" element={<Notificacoes />} />
          <Route path="/pendencias" element={<Pendencias />} />
          <Route path="/mais" element={<Mais />} />

          <Route element={<RotaProtegida perfis={['GESTOR', 'MECANICO']} />}>
            <Route path="/pecas" element={<Pecas />} />
          </Route>
          <Route element={<RotaProtegida perfis={['GESTOR', 'OPERADOR']} />}>
            <Route path="/horas" element={<Horas />} />
            <Route path="/horas/nova" element={<HorasForm />} />
          </Route>
          <Route element={<RotaProtegida perfis={GESTOR} />}>
            <Route path="/manutencoes/:id/editar" element={<ManutencaoForm />} />
            <Route path="/equipamentos/novo" element={<EquipamentoForm />} />
            <Route path="/equipamentos/:id/editar" element={<EquipamentoForm />} />
            <Route path="/pecas/nova" element={<PecaForm />} />
            <Route path="/pecas/:id/editar" element={<PecaForm />} />
            <Route path="/pessoas" element={<Navigate to="/pessoas/operadores" replace />} />
            <Route path="/pessoas/:tipo" element={<Pessoas />} />
            <Route path="/pessoas/:tipo/novo" element={<PessoaForm />} />
            <Route path="/pessoas/:tipo/:id" element={<PessoaForm />} />
            <Route path="/relatorio" element={<Relatorio />} />
          </Route>
        </Route>
      </Route>
      <Route path="*" element={<Navigate to="/" replace />} />
    </Routes>
  )
}
