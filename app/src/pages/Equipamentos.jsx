import { Link, useNavigate, useSearchParams } from 'react-router-dom'
import { equipamentos } from '../api/recursos'
import { Carregando, Erro, Vazio } from '../components/Estado'
import Icone from '../components/Icone'
import { SeloEquipamento } from '../components/Selos'
import useCarregar from '../components/useCarregar'
import { useAuth } from '../context/AuthContext'
import { horas, STATUS_EQUIPAMENTO } from '../util/formato'

/** Frota de equipamentos, com busca e filtro por status. */
export default function Equipamentos() {
  const { gestor } = useAuth()
  const navegar = useNavigate()
  const [params, setParams] = useSearchParams()
  const status = params.get('status') || ''
  const busca = params.get('q') || ''
  const { dados, carregando, erro, recarregar } = useCarregar(() => equipamentos.listar(), [])

  function mudarParam(chave, valor) {
    const novos = new URLSearchParams(params)
    if (valor) novos.set(chave, valor)
    else novos.delete(chave)
    setParams(novos, { replace: true })
  }

  const termo = busca.trim().toLowerCase()
  const lista = (dados || [])
    .filter((e) => !status || e.status === status)
    .filter((e) => !termo || [e.patrimonio, e.tipo, e.marca, e.modelo].join(' ').toLowerCase().includes(termo))

  return (
    <section>
      <div className="titulo-pagina">
        <h1>Equipamentos</h1>
        {gestor && (
          <Link to="/equipamentos/novo" className="btn btn-primario">
            <Icone nome="mais" tamanho={18} /> Novo equipamento
          </Link>
        )}
      </div>

      <div className="filtros">
        <label className="busca">
          <Icone nome="busca" tamanho={18} />
          <input
            type="search"
            placeholder="Buscar por patrimônio, tipo, marca, modelo..."
            value={busca}
            onChange={(e) => mudarParam('q', e.target.value)}
            aria-label="Buscar equipamentos"
          />
        </label>
        <div className="chips" role="group" aria-label="Filtrar por status">
          {[['', 'Todos'], ...Object.entries(STATUS_EQUIPAMENTO)].map(([valor, rotulo]) => (
            <button
              key={valor}
              className={`chip ${status === valor ? 'chip-ativo' : ''}`}
              onClick={() => mudarParam('status', valor)}
              aria-pressed={status === valor}
            >
              {rotulo}
            </button>
          ))}
        </div>
      </div>

      {carregando && !dados ? (
        <Carregando />
      ) : erro && !dados ? (
        <Erro erro={erro} tentarDeNovo={recarregar} />
      ) : lista.length === 0 ? (
        <Vazio>Nenhum equipamento encontrado.</Vazio>
      ) : (
        <>
          <ul className="lista-cartoes">
            {lista.map((e) => (
              <li key={e.id}>
                <Link to={`/equipamentos/${e.id}`} className="cartao-item">
                  <div className="cartao-linha">
                    <span className="patrimonio">{e.patrimonio}</span>
                    <SeloEquipamento status={e.status} />
                  </div>
                  <p className="cartao-nome">
                    {e.tipo} · {e.marca} {e.modelo}
                  </p>
                  <div className="cartao-dados">
                    <span>Ano {e.ano}</span>
                    <span>Horímetro {horas(e.horimetro)}</span>
                  </div>
                </Link>
              </li>
            ))}
          </ul>

          <div className="tabela-envolve">
            <table className="tabela">
              <thead>
                <tr>
                  <th>Patrimônio</th>
                  <th>Tipo</th>
                  <th>Marca / modelo</th>
                  <th className="num">Ano</th>
                  <th className="num">Horímetro</th>
                  <th>Status</th>
                </tr>
              </thead>
              <tbody>
                {lista.map((e) => (
                  <tr key={e.id} className="clicavel" onClick={() => navegar(`/equipamentos/${e.id}`)}>
                    <td>
                      <Link to={`/equipamentos/${e.id}`} className="patrimonio" onClick={(ev) => ev.stopPropagation()}>
                        {e.patrimonio}
                      </Link>
                    </td>
                    <td>{e.tipo}</td>
                    <td>
                      {e.marca} {e.modelo}
                    </td>
                    <td className="num">{e.ano}</td>
                    <td className="num">{horas(e.horimetro)}</td>
                    <td>
                      <SeloEquipamento status={e.status} />
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </>
      )}
    </section>
  )
}
