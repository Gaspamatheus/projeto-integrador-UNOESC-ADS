import { Link, useNavigate, useSearchParams } from 'react-router-dom'
import { pecas } from '../api/recursos'
import { Carregando, Erro, Vazio } from '../components/Estado'
import Icone from '../components/Icone'
import useCarregar from '../components/useCarregar'
import { useAuth } from '../context/AuthContext'
import { dataHoraBR, quantidade } from '../util/formato'

/** Estoque de peças. Peças no mínimo ou abaixo dele aparecem destacadas. O mecânico só consulta. */
export default function Pecas() {
  const { gestor } = useAuth()
  const navegar = useNavigate()
  const [params, setParams] = useSearchParams()
  const somenteBaixo = params.get('filtro') === 'baixo'
  const busca = params.get('q') || ''
  const { dados, carregando, erro, recarregar } = useCarregar(() => pecas.listar(), [])

  function mudarParam(chave, valor) {
    const novos = new URLSearchParams(params)
    if (valor) novos.set(chave, valor)
    else novos.delete(chave)
    setParams(novos, { replace: true })
  }

  const termo = busca.trim().toLowerCase()
  const lista = (dados || [])
    .filter((p) => !somenteBaixo || p.estoqueBaixo)
    .filter((p) => !termo || [p.codigo, p.nome, p.fabricante, p.localizacao].join(' ').toLowerCase().includes(termo))
  const totalBaixo = (dados || []).filter((p) => p.estoqueBaixo).length
  const abrir = (p) => gestor && navegar(`/pecas/${p.id}/editar`)

  const Estoque = ({ p }) => (
    <span className={p.estoqueBaixo ? 'estoque-baixo' : ''}>
      {p.estoqueBaixo && <Icone nome="alerta" tamanho={14} />} {quantidade(p.quantidadeEstoque)} {p.unidade}
    </span>
  )

  return (
    <section>
      <div className="titulo-pagina">
        <h1>Peças</h1>
        {gestor && (
          <Link to="/pecas/nova" className="btn btn-primario">
            <Icone nome="mais" tamanho={18} /> Nova peça
          </Link>
        )}
      </div>

      <div className="filtros">
        <label className="busca">
          <Icone nome="busca" tamanho={18} />
          <input
            type="search"
            placeholder="Buscar por código, nome, fabricante..."
            value={busca}
            onChange={(e) => mudarParam('q', e.target.value)}
            aria-label="Buscar peças"
          />
        </label>
        <div className="chips" role="group" aria-label="Filtrar estoque">
          <button className={`chip ${!somenteBaixo ? 'chip-ativo' : ''}`} onClick={() => mudarParam('filtro', '')} aria-pressed={!somenteBaixo}>
            Todas
          </button>
          <button className={`chip ${somenteBaixo ? 'chip-ativo' : ''}`} onClick={() => mudarParam('filtro', 'baixo')} aria-pressed={somenteBaixo}>
            Estoque baixo {totalBaixo > 0 && <span className="contador">{totalBaixo}</span>}
          </button>
        </div>
      </div>

      {carregando && !dados ? (
        <Carregando />
      ) : erro && !dados ? (
        <Erro erro={erro} tentarDeNovo={recarregar} />
      ) : lista.length === 0 ? (
        <Vazio>Nenhuma peça encontrada.</Vazio>
      ) : (
        <>
          <ul className="lista-cartoes">
            {lista.map((p) => {
              const conteudo = (
                <>
                  <div className="cartao-linha">
                    <span className="patrimonio">{p.codigo}</span>
                    <Estoque p={p} />
                  </div>
                  <p className="cartao-nome">
                    {p.nome}
                    {p.fabricante && ` · ${p.fabricante}`}
                  </p>
                  <div className="cartao-dados">
                    <span>
                      Mínimo {quantidade(p.estoqueMinimo)} {p.unidade}
                    </span>
                    {p.localizacao && <span>{p.localizacao}</span>}
                  </div>
                </>
              )
              return (
                <li key={p.id}>
                  {gestor ? (
                    <Link to={`/pecas/${p.id}/editar`} className={`cartao-item ${p.estoqueBaixo ? 'cartao-alerta' : ''}`}>
                      {conteudo}
                    </Link>
                  ) : (
                    <div className={`cartao-item ${p.estoqueBaixo ? 'cartao-alerta' : ''}`}>{conteudo}</div>
                  )}
                </li>
              )
            })}
          </ul>

          <div className="tabela-envolve">
            <table className="tabela">
              <thead>
                <tr>
                  <th>Código</th>
                  <th>Nome</th>
                  <th>Fabricante</th>
                  <th className="num">Estoque</th>
                  <th className="num">Mínimo</th>
                  <th>Localização</th>
                  <th>Última movimentação</th>
                </tr>
              </thead>
              <tbody>
                {lista.map((p) => (
                  <tr key={p.id} className={gestor ? 'clicavel' : ''} onClick={() => abrir(p)}>
                    <td className="patrimonio">{p.codigo}</td>
                    <td>{p.nome}</td>
                    <td>{p.fabricante || '—'}</td>
                    <td className="num">
                      <Estoque p={p} />
                    </td>
                    <td className="num">
                      {quantidade(p.estoqueMinimo)} {p.unidade}
                    </td>
                    <td>{p.localizacao || '—'}</td>
                    <td>{dataHoraBR(p.ultimaAtualizacaoEstoque)}</td>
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
