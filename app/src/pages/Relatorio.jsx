import { useState } from 'react'
import { Link } from 'react-router-dom'
import { relatorios } from '../api/recursos'
import Campo from '../components/Campo'
import { Carregando, Erro, Vazio } from '../components/Estado'
import Icone from '../components/Icone'
import { SeloPrioridade, SeloStatus } from '../components/Selos'
import useCarregar from '../components/useCarregar'
import { dataBR, dataHoraBR, diasAtrasISO, hojeISO, moeda, STATUS_MANUTENCAO, TIPO_MANUTENCAO } from '../util/formato'

/** Relatório de manutenções abertas em um período (gerado pela API), pronto para imprimir. */
export default function Relatorio() {
  // período padrão: últimos 30 dias
  const [periodo, setPeriodo] = useState({ inicio: diasAtrasISO(30), fim: hojeISO() })
  const [consulta, setConsulta] = useState(periodo)
  const { dados: r, carregando, erro, recarregar } = useCarregar(
    () => relatorios.manutencoes(consulta.inicio, consulta.fim),
    [consulta.inicio, consulta.fim]
  )

  const mudar = (e) => setPeriodo({ ...periodo, [e.target.name]: e.target.value })
  function gerar(e) {
    e.preventDefault()
    if (periodo.inicio === consulta.inicio && periodo.fim === consulta.fim) recarregar()
    else setConsulta(periodo)
  }

  return (
    <section className="relatorio">
      <div className="titulo-pagina">
        <h1>Relatório de manutenções</h1>
        {r && (
          <button className="btn nao-imprimir" onClick={() => window.print()}>
            <Icone nome="impressora" tamanho={18} /> Imprimir
          </button>
        )}
      </div>

      <form className="painel periodo nao-imprimir" onSubmit={gerar} noValidate>
        <Campo rotulo="De" nome="inicio" type="date" value={periodo.inicio} onChange={mudar} max={periodo.fim} />
        <Campo rotulo="Até" nome="fim" type="date" value={periodo.fim} onChange={mudar} min={periodo.inicio} />
        <button className="btn btn-primario" disabled={!periodo.inicio || !periodo.fim}>
          Gerar
        </button>
      </form>

      {carregando && !r ? (
        <Carregando />
      ) : erro ? (
        <Erro erro={erro} tentarDeNovo={recarregar} />
      ) : (
        r && (
          <>
            <p className="ajuda-pagina">
              Manutenções abertas de {dataBR(r.periodoInicial)} a {dataBR(r.periodoFinal)} · gerado em{' '}
              {dataHoraBR(r.dataGeracao)}. Manutenções canceladas não entram no custo.
            </p>

            <div className="indicadores">
              <div className="indicador">
                <span>Manutenções</span>
                <strong>{r.totalManutencoes}</strong>
              </div>
              <div className="indicador">
                <span>Custo total</span>
                <strong>{moeda(r.custoTotal)}</strong>
              </div>
              {Object.entries(TIPO_MANUTENCAO).map(([tipo, rotulo]) => (
                <div className="indicador" key={tipo}>
                  <span>{rotulo}s</span>
                  <strong>{r.quantidadePorTipo?.[tipo] ?? 0}</strong>
                </div>
              ))}
            </div>

            {r.totalManutencoes === 0 ? (
              <Vazio>Nenhuma manutenção aberta neste período.</Vazio>
            ) : (
              <div className="grade-relatorio">
                <div className="painel">
                  <h2>Por status</h2>
                  <ul className="barras">
                    {Object.entries(STATUS_MANUTENCAO).map(([status, rotulo]) => {
                      const qtd = r.quantidadePorStatus?.[status] ?? 0
                      return (
                        <li key={status}>
                          <span>{rotulo}</span>
                          <span className="barra">
                            <span className={`barra-cheia barra-${status.toLowerCase()}`} style={{ width: `${(qtd / r.totalManutencoes) * 100}%` }} />
                          </span>
                          <strong>{qtd}</strong>
                        </li>
                      )
                    })}
                  </ul>
                </div>

                <div className="painel">
                  <h2>Por equipamento</h2>
                  <table className="tabela tabela-simples">
                    <thead>
                      <tr>
                        <th>Equipamento</th>
                        <th className="num">Qtd.</th>
                        <th className="num">Custo</th>
                      </tr>
                    </thead>
                    <tbody>
                      {r.porEquipamento.map((e) => (
                        <tr key={e.equipamentoId}>
                          <td>
                            <Link to={`/equipamentos/${e.equipamentoId}`} className="patrimonio">
                              {e.patrimonio}
                            </Link>{' '}
                            <small className="suave">{e.modelo}</small>
                          </td>
                          <td className="num">{e.quantidadeManutencoes}</td>
                          <td className="num">{moeda(e.custoTotal)}</td>
                        </tr>
                      ))}
                    </tbody>
                  </table>
                </div>

                <div className="painel painel-largo">
                  <h2>Manutenções do período</h2>
                  <div className="tabela-rolagem">
                    <table className="tabela tabela-simples">
                      <thead>
                        <tr>
                          <th>Nº</th>
                          <th>Equipamento</th>
                          <th>Tipo</th>
                          <th>Prioridade</th>
                          <th>Abertura</th>
                          <th>Conclusão</th>
                          <th>Status</th>
                          <th className="num">Custo</th>
                        </tr>
                      </thead>
                      <tbody>
                        {r.manutencoes.map((m) => (
                          <tr key={m.id}>
                            <td>
                              <Link to={`/manutencoes/${m.id}`}>{m.id}</Link>
                            </td>
                            <td className="patrimonio">{m.equipamentoPatrimonio}</td>
                            <td>{TIPO_MANUTENCAO[m.tipo]}</td>
                            <td>
                              <SeloPrioridade prioridade={m.prioridade} />
                            </td>
                            <td>{dataBR(m.dataAbertura)}</td>
                            <td>{dataBR(m.dataConclusao)}</td>
                            <td>
                              <SeloStatus status={m.status} />
                            </td>
                            <td className="num">{moeda(m.custoTotal)}</td>
                          </tr>
                        ))}
                      </tbody>
                    </table>
                  </div>
                </div>
              </div>
            )}
          </>
        )
      )}
    </section>
  )
}
