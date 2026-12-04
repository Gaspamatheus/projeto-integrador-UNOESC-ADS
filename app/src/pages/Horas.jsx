import { useState } from 'react'
import { Link } from 'react-router-dom'
import { horas } from '../api/recursos'
import { Carregando, Erro, Vazio } from '../components/Estado'
import Icone from '../components/Icone'
import useCarregar from '../components/useCarregar'
import useFila from '../components/useFila'
import { useAuth } from '../context/AuthContext'
import { useAviso } from '../context/AvisoContext'
import { dataBR, dataHora, horas as fmtHoras } from '../util/formato'

/**
 * Horas de operação lançadas. O operador vê as dele; o gestor vê todas e pode excluir
 * um lançamento errado (o horímetro do equipamento é corrigido pela API).
 */
export default function Horas() {
  const { usuario, gestor, operador } = useAuth()
  const mostrarAviso = useAviso()
  const { versao, pendentes } = useFila()
  const [busca, setBusca] = useState('')
  const [erroAcao, setErroAcao] = useState(null)
  const { dados, carregando, erro, recarregar } = useCarregar(
    () => horas.listar(operador ? { operadorId: usuario.id } : undefined),
    [versao, usuario.id, operador]
  )

  const termo = busca.trim().toLowerCase()
  const lista = (dados || []).filter(
    (r) => !termo || [r.equipamentoPatrimonio, r.operadorNome, r.observacao].join(' ').toLowerCase().includes(termo)
  )
  const total = lista.reduce((soma, r) => soma + Number(r.horas), 0)
  const naFila = pendentes.filter((i) => i.tipo === 'horas')

  async function excluir(r) {
    if (!window.confirm(`Excluir ${fmtHoras(r.horas)} do ${r.equipamentoPatrimonio} em ${dataBR(r.data)}? O horímetro será corrigido.`)) return
    setErroAcao(null)
    try {
      await horas.excluir(r.id)
      mostrarAviso('Lançamento excluído e horímetro corrigido.')
      recarregar()
    } catch (e) {
      setErroAcao(e)
    }
  }

  return (
    <section>
      <div className="titulo-pagina">
        <h1>{operador ? 'Minhas horas' : 'Horas de operação'}</h1>
        <Link to="/horas/nova" className="btn btn-primario">
          <Icone nome="mais" tamanho={18} /> Lançar horas
        </Link>
      </div>

      <div className="filtros">
        <label className="busca">
          <Icone nome="busca" tamanho={18} />
          <input
            type="search"
            placeholder={gestor ? 'Buscar por patrimônio, operador...' : 'Buscar por patrimônio...'}
            value={busca}
            onChange={(e) => setBusca(e.target.value)}
            aria-label="Buscar lançamentos"
          />
        </label>
      </div>

      <Erro erro={erroAcao} />

      {naFila.length > 0 && (
        <ul className="lista-cartoes lista-pendentes">
          {naFila.map((item) => (
            <li key={item.idCliente} className="cartao-item item-pendente">
              <div className="cartao-linha">
                <strong>{item.descricao}</strong>
                <span className="selo selo-pendente">Aguardando envio</span>
              </div>
              <small>Lançado em {dataHora(item.criadoEm)}, sem internet</small>
            </li>
          ))}
        </ul>
      )}

      {carregando && !dados ? (
        <Carregando />
      ) : erro && !dados ? (
        <Erro erro={erro} tentarDeNovo={recarregar} />
      ) : lista.length === 0 ? (
        <Vazio>Nenhum lançamento encontrado.</Vazio>
      ) : (
        <div className="painel">
          <div className="cartao-linha resumo-lista">
            <span>
              {lista.length} {lista.length === 1 ? 'lançamento' : 'lançamentos'}
            </span>
            <strong>Total {fmtHoras(total)}</strong>
          </div>
          <ul className="linha-tempo">
            {lista.map((r) => (
              <li key={r.id}>
                <div className="cartao-linha">
                  <strong>
                    <Link to={`/equipamentos/${r.equipamentoId}`}>{r.equipamentoPatrimonio}</Link> · {dataBR(r.data)}
                  </strong>
                  <span className="linha-acoes">
                    <span className="numero">{fmtHoras(r.horas)}</span>
                    {gestor && (
                      <button className="btn-icone" onClick={() => excluir(r)} aria-label={`Excluir lançamento de ${dataBR(r.data)}`}>
                        <Icone nome="lixo" tamanho={18} />
                      </button>
                    )}
                  </span>
                </div>
                <small>
                  {gestor && r.operadorNome}
                  {gestor && r.observacao && ' · '}
                  {r.observacao}
                </small>
              </li>
            ))}
          </ul>
        </div>
      )}
    </section>
  )
}
