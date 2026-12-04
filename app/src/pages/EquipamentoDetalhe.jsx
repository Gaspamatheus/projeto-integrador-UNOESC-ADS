import { useState } from 'react'
import { Link, useNavigate, useParams } from 'react-router-dom'
import { equipamentos, horas, manutencoes } from '../api/recursos'
import { Carregando, Erro, Vazio } from '../components/Estado'
import Icone from '../components/Icone'
import ListaManutencoes from '../components/ListaManutencoes'
import { SeloEquipamento } from '../components/Selos'
import useCarregar from '../components/useCarregar'
import useFila from '../components/useFila'
import { useAuth } from '../context/AuthContext'
import { useAviso } from '../context/AvisoContext'
import { dataBR, horas as fmtHoras, moeda } from '../util/formato'

/** Ficha do equipamento com o histórico de manutenções e de horas de operação. */
export default function EquipamentoDetalhe() {
  const { id } = useParams()
  const navegar = useNavigate()
  const mostrarAviso = useAviso()
  const { gestor, operador } = useAuth()
  const { versao } = useFila()
  const { dados, carregando, erro, recarregar } = useCarregar(
    () =>
      Promise.all([
        equipamentos.buscar(id),
        manutencoes.listar({ equipamentoId: id }),
        gestor || operador ? horas.listar({ equipamentoId: id }) : Promise.resolve([])
      ]),
    [id, versao]
  )
  const [ocupado, setOcupado] = useState(false)
  const [erroAcao, setErroAcao] = useState(null)

  if (carregando && !dados) return <Carregando />
  if (erro && !dados) return <Erro erro={erro} tentarDeNovo={recarregar} />

  const [eq, historico, registros] = dados
  const custoTotal = historico
    .filter((m) => m.status !== 'CANCELADA')
    .reduce((soma, m) => soma + Number(m.custoTotal), 0)

  async function alternarAtivo() {
    const novo = eq.status === 'INATIVO' ? 'ATIVO' : 'INATIVO'
    const pergunta =
      novo === 'INATIVO'
        ? `Inativar ${eq.patrimonio}? Ele não poderá receber horas nem novas manutenções.`
        : `Reativar ${eq.patrimonio}?`
    if (!window.confirm(pergunta)) return
    setOcupado(true)
    setErroAcao(null)
    try {
      await equipamentos.alterarStatus(eq.id, novo)
      mostrarAviso(novo === 'INATIVO' ? 'Equipamento inativado.' : 'Equipamento reativado.')
      recarregar()
    } catch (e) {
      setErroAcao(e)
    } finally {
      setOcupado(false)
    }
  }

  async function excluir() {
    if (!window.confirm(`Excluir ${eq.patrimonio}? Essa ação não pode ser desfeita.`)) return
    setOcupado(true)
    setErroAcao(null)
    try {
      await equipamentos.excluir(eq.id)
      mostrarAviso('Equipamento excluído.')
      navegar('/equipamentos', { replace: true })
    } catch (e) {
      setErroAcao(e)
      setOcupado(false)
    }
  }

  return (
    <section>
      <Link to="/equipamentos" className="voltar">
        <Icone nome="voltar" tamanho={18} /> Equipamentos
      </Link>
      <div className="titulo-pagina">
        <h1>
          {eq.patrimonio}
          <br />
          <small>
            {eq.tipo} · {eq.marca} {eq.modelo}
          </small>
        </h1>
        <SeloEquipamento status={eq.status} />
      </div>

      <Erro erro={erroAcao} />

      <div className="acoes">
        {eq.status !== 'INATIVO' && (
          <Link to={`/manutencoes/nova?equipamento=${eq.id}`} className="btn btn-primario">
            <Icone nome="chave" tamanho={18} /> {gestor ? 'Nova manutenção' : 'Solicitar manutenção'}
          </Link>
        )}
        {(gestor || operador) && eq.status !== 'INATIVO' && (
          <Link to={`/horas/nova?equipamento=${eq.id}`} className="btn">
            <Icone nome="relogio" tamanho={18} /> Lançar horas
          </Link>
        )}
        {gestor && (
          <>
            <Link to={`/equipamentos/${eq.id}/editar`} className="btn">
              <Icone nome="editar" tamanho={18} /> Editar
            </Link>
            <button
              className="btn"
              onClick={alternarAtivo}
              disabled={ocupado || eq.status === 'EM_MANUTENCAO'}
              title={eq.status === 'EM_MANUTENCAO' ? 'Conclua ou cancele as manutenções antes' : undefined}
            >
              <Icone nome="energia" tamanho={18} /> {eq.status === 'INATIVO' ? 'Reativar' : 'Inativar'}
            </button>
            <button className="btn btn-perigo" onClick={excluir} disabled={ocupado}>
              <Icone nome="lixo" tamanho={18} /> Excluir
            </button>
          </>
        )}
      </div>

      <div className="painel bloco">
        <dl className="dados">
          <div>
            <dt>Ano</dt>
            <dd>{eq.ano}</dd>
          </div>
          <div>
            <dt>Horímetro</dt>
            <dd>{fmtHoras(eq.horimetro)}</dd>
          </div>
          <div>
            <dt>Manutenções</dt>
            <dd>{historico.length}</dd>
          </div>
          <div>
            <dt>Custo com manutenção</dt>
            <dd>{moeda(custoTotal)}</dd>
          </div>
        </dl>
      </div>

      <h2 className="titulo-secao">Histórico de manutenções</h2>
      {historico.length === 0 ? (
        <Vazio>Este equipamento ainda não teve manutenções.</Vazio>
      ) : (
        <ListaManutencoes lista={historico} />
      )}

      {(gestor || operador) && (
        <>
          <h2 className="titulo-secao">Horas de operação</h2>
          {registros.length === 0 ? (
            <Vazio>Nenhuma hora lançada.</Vazio>
          ) : (
            <div className="painel">
              <ul className="linha-tempo">
                {registros.slice(0, 15).map((r) => (
                  <li key={r.id}>
                    <div className="cartao-linha">
                      <strong>{dataBR(r.data)}</strong>
                      <span className="numero">{fmtHoras(r.horas)}</span>
                    </div>
                    <small>
                      {r.operadorNome}
                      {r.observacao && ` · ${r.observacao}`}
                    </small>
                  </li>
                ))}
              </ul>
            </div>
          )}
        </>
      )}
    </section>
  )
}
