import { Link, Navigate } from 'react-router-dom'
import Icone from '../components/Icone'
import { menuDo } from '../components/menus'
import { useAuth } from '../context/AuthContext'

/** No celular, os itens do menu que não cabem na barra de baixo ficam aqui. */
export default function Mais() {
  const { usuario, sair } = useAuth()
  const extras = menuDo(usuario.perfil).filter((item) => item.extra)
  if (extras.length === 0) return <Navigate to="/" replace />

  return (
    <section>
      <div className="titulo-pagina">
        <h1>Mais opções</h1>
      </div>
      <ul className="lista-links">
        {extras.map((item) => (
          <li key={item.para}>
            <Link to={item.para}>
              <Icone nome={item.icone} /> <span>{item.rotulo}</span> <Icone nome="avancar" tamanho={18} />
            </Link>
          </li>
        ))}
        <li>
          <Link to="/pendencias">
            <Icone nome="enviar" /> <span>Pendências offline</span> <Icone nome="avancar" tamanho={18} />
          </Link>
        </li>
        <li>
          <a href="/swagger-ui.html" target="_blank" rel="noreferrer">
            <Icone nome="documento" /> <span>Documentação da API (Swagger)</span> <Icone nome="avancar" tamanho={18} />
          </a>
        </li>
        <li>
          <button onClick={sair}>
            <Icone nome="sair" /> <span>Sair</span>
          </button>
        </li>
      </ul>
    </section>
  )
}
