import { Link, useNavigate } from 'react-router-dom'
import { dataBR, diasAte, moeda } from '../util/formato'
import { SeloPrioridade, SeloStatus, SeloTipo } from './Selos'

const emAberto = (m) => m.status === 'ABERTA' || m.status === 'EM_ANDAMENTO'

/** true quando a data prevista já passou e a manutenção continua em aberto. */
export function estaAtrasada(m) {
  return Boolean(m.dataPrevista) && emAberto(m) && diasAte(m.dataPrevista) < 0
}

/**
 * Lista de manutenções: cartões no celular e tabela no computador.
 * `compacta` mostra só uma lista simples (usada nos painéis da tela inicial).
 * `meuId` destaca as manutenções em que o mecânico logado é o responsável.
 */
export default function ListaManutencoes({ lista, compacta = false, meuId }) {
  const navegar = useNavigate()

  if (compacta) {
    return (
      <ul className="linha-tempo">
        {lista.map((m) => (
          <li key={m.id}>
            <Link to={`/manutencoes/${m.id}`} className="linha-link">
              <div className="cartao-linha">
                <strong>
                  nº {m.id} · {m.equipamentoPatrimonio}
                </strong>
                <span className="selos">
                  <SeloPrioridade prioridade={m.prioridade} />
                  <SeloStatus status={m.status} />
                </span>
              </div>
              <span className="texto-curto">{m.descricao}</span>
              <small>
                Aberta em {dataBR(m.dataAbertura)}
                {m.mecanicoNome ? ` · ${m.mecanicoNome}` : ' · sem mecânico'}
                {estaAtrasada(m) && <span className="atrasada"> · atrasada</span>}
              </small>
            </Link>
          </li>
        ))}
      </ul>
    )
  }

  const destaque = (m) => (meuId && m.mecanicoId === meuId ? 'destaque' : '')

  return (
    <>
      <ul className="lista-cartoes">
        {lista.map((m) => (
          <li key={m.id}>
            <Link to={`/manutencoes/${m.id}`} className={`cartao-item ${destaque(m)}`}>
              <div className="cartao-linha">
                <span className="patrimonio">
                  nº {m.id} · {m.equipamentoPatrimonio}
                </span>
                <SeloStatus status={m.status} />
              </div>
              <p className="cartao-nome">
                {m.equipamentoModelo} — {m.descricao}
              </p>
              <div className="cartao-dados">
                <SeloPrioridade prioridade={m.prioridade} />
                <SeloTipo tipo={m.tipo} />
                <span>{m.mecanicoNome || 'Sem mecânico'}</span>
                <span>Aberta {dataBR(m.dataAbertura)}</span>
                {m.dataPrevista && (
                  <span className={estaAtrasada(m) ? 'atrasada' : ''}>Prevista {dataBR(m.dataPrevista)}</span>
                )}
                {Number(m.custoTotal) > 0 && <span>{moeda(m.custoTotal)}</span>}
              </div>
            </Link>
          </li>
        ))}
      </ul>

      <div className="tabela-envolve">
        <table className="tabela">
          <thead>
            <tr>
              <th>Nº</th>
              <th>Equipamento</th>
              <th>Descrição</th>
              <th>Tipo</th>
              <th>Prioridade</th>
              <th>Mecânico</th>
              <th>Abertura</th>
              <th>Prevista</th>
              <th className="num">Custo</th>
              <th>Status</th>
            </tr>
          </thead>
          <tbody>
            {lista.map((m) => (
              <tr key={m.id} className={`clicavel ${destaque(m)}`} onClick={() => navegar(`/manutencoes/${m.id}`)}>
                <td>
                  <Link to={`/manutencoes/${m.id}`} onClick={(e) => e.stopPropagation()}>
                    {m.id}
                  </Link>
                </td>
                <td>
                  <span className="patrimonio">{m.equipamentoPatrimonio}</span>
                  <br />
                  <small>{m.equipamentoModelo}</small>
                </td>
                <td className="celula-texto">{m.descricao}</td>
                <td>{m.tipo === 'PREVENTIVA' ? 'Preventiva' : 'Corretiva'}</td>
                <td>
                  <SeloPrioridade prioridade={m.prioridade} />
                </td>
                <td>{m.mecanicoNome || <span className="suave">—</span>}</td>
                <td>{dataBR(m.dataAbertura)}</td>
                <td className={estaAtrasada(m) ? 'atrasada' : ''}>{dataBR(m.dataPrevista)}</td>
                <td className="num">{moeda(m.custoTotal)}</td>
                <td>
                  <SeloStatus status={m.status} />
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </>
  )
}
