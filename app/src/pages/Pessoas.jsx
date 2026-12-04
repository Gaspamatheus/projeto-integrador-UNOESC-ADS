import { Link, Navigate, NavLink, useParams } from 'react-router-dom'
import { pessoas, TIPOS_PESSOA } from '../api/recursos'
import { Carregando, Erro, Vazio } from '../components/Estado'
import Icone from '../components/Icone'
import { SeloAtivo } from '../components/Selos'
import useCarregar from '../components/useCarregar'

/** Cadastro de pessoas (gestor), com uma aba para cada perfil. */
export default function Pessoas() {
  const { tipo } = useParams()
  const config = TIPOS_PESSOA[tipo]
  const { dados, carregando, erro, recarregar } = useCarregar(
    () => (config ? pessoas.listar(tipo) : Promise.resolve([])),
    [tipo]
  )
  if (!config) return <Navigate to="/pessoas/operadores" replace />

  return (
    <section>
      <div className="titulo-pagina">
        <h1>Pessoas</h1>
        <Link to={`/pessoas/${tipo}/novo`} className="btn btn-primario">
          <Icone nome="mais" tamanho={18} /> Novo {config.singular.toLowerCase()}
        </Link>
      </div>

      <nav className="abas" aria-label="Perfis">
        {Object.entries(TIPOS_PESSOA).map(([chave, t]) => (
          <NavLink key={chave} to={`/pessoas/${chave}`} className={({ isActive }) => `aba ${isActive ? 'aba-ativa' : ''}`}>
            {t.plural}
          </NavLink>
        ))}
      </nav>

      {carregando && !dados ? (
        <Carregando />
      ) : erro && !dados ? (
        <Erro erro={erro} tentarDeNovo={recarregar} />
      ) : dados.length === 0 ? (
        <Vazio>Nenhum {config.singular.toLowerCase()} cadastrado.</Vazio>
      ) : (
        <ul className="lista-cartoes">
          {dados.map((p) => (
            <li key={p.id}>
              <Link to={`/pessoas/${tipo}/${p.id}`} className={`cartao-item ${p.ativo ? '' : 'cartao-inativo'}`}>
                <div className="cartao-linha">
                  <strong>{p.nome}</strong>
                  <SeloAtivo ativo={p.ativo} />
                </div>
                <p className="cartao-nome">{p.email}</p>
                <div className="cartao-dados">
                  {p.matricula && <span>Matrícula {p.matricula}</span>}
                  {p.registroProfissional && <span>Registro {p.registroProfissional}</span>}
                  {p.especialidade && <span>{p.especialidade}</span>}
                </div>
              </Link>
            </li>
          ))}
        </ul>
      )}
    </section>
  )
}
