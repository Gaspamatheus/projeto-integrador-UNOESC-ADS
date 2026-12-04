import { useState } from 'react'
import { Link } from 'react-router-dom'
import { notificacoes } from '../api/recursos'
import { Carregando, Erro, Vazio } from '../components/Estado'
import Icone from '../components/Icone'
import useCarregar from '../components/useCarregar'
import { avisarNotificacoesMudaram } from '../components/useNaoLidas'
import { useAuth } from '../context/AuthContext'
import { dataHoraBR } from '../util/formato'

const TITULO = {
  MANUTENCAO_ATRIBUIDA: 'Manutenção designada para você',
  MANUTENCAO_CONCLUIDA: 'Manutenção concluída',
  MANUTENCAO_CANCELADA: 'Manutenção cancelada'
}

/** Avisos gerados pela API: designação de mecânico, conclusão e cancelamento de manutenções. */
export default function Notificacoes() {
  const { usuario } = useAuth()
  const [somenteNaoLidas, setSomenteNaoLidas] = useState(false)
  const [erroAcao, setErroAcao] = useState(null)
  const { dados, carregando, erro, recarregar } = useCarregar(() => notificacoes.listar(usuario.id), [usuario.id])

  const lista = (dados || []).filter((n) => !somenteNaoLidas || !n.lida)
  const naoLidas = (dados || []).filter((n) => !n.lida)

  async function agir(fn) {
    setErroAcao(null)
    try {
      await fn()
      avisarNotificacoesMudaram()
      recarregar()
    } catch (e) {
      setErroAcao(e)
    }
  }

  const marcarTodas = () => agir(() => Promise.all(naoLidas.map((n) => notificacoes.marcarComoLida(n.id))))

  return (
    <section>
      <div className="titulo-pagina">
        <h1>Avisos</h1>
        {naoLidas.length > 0 && (
          <button className="btn" onClick={marcarTodas}>
            <Icone nome="check" tamanho={18} /> Marcar todos como lidos
          </button>
        )}
      </div>

      <div className="chips filtros" role="group" aria-label="Filtrar avisos">
        <button className={`chip ${!somenteNaoLidas ? 'chip-ativo' : ''}`} onClick={() => setSomenteNaoLidas(false)} aria-pressed={!somenteNaoLidas}>
          Todos
        </button>
        <button className={`chip ${somenteNaoLidas ? 'chip-ativo' : ''}`} onClick={() => setSomenteNaoLidas(true)} aria-pressed={somenteNaoLidas}>
          Não lidos {naoLidas.length > 0 && <span className="contador">{naoLidas.length}</span>}
        </button>
      </div>

      <Erro erro={erroAcao} />

      {carregando && !dados ? (
        <Carregando />
      ) : erro && !dados ? (
        <Erro erro={erro} tentarDeNovo={recarregar} />
      ) : lista.length === 0 ? (
        <Vazio>{somenteNaoLidas ? 'Nenhum aviso novo.' : 'Você ainda não recebeu avisos.'}</Vazio>
      ) : (
        <ul className="lista-cartoes lista-avisos">
          {lista.map((n) => (
            <li key={n.id} className={`cartao-item aviso-item ${n.lida ? 'lida' : 'nao-lida'}`}>
              <div className="cartao-linha">
                <strong>{TITULO[n.tipo] || 'Aviso'}</strong>
                <small>{dataHoraBR(n.dataEnvio)}</small>
              </div>
              <p>{n.mensagem}</p>
              <div className="acoes-item">
                <Link
                  to={`/manutencoes/${n.manutencaoId}`}
                  className="btn btn-pequeno btn-primario"
                  onClick={() => !n.lida && notificacoes.marcarComoLida(n.id).then(avisarNotificacoesMudaram).catch(() => {})}
                >
                  Ver manutenção nº {n.manutencaoId}
                </Link>
                {!n.lida && (
                  <button className="btn btn-pequeno" onClick={() => agir(() => notificacoes.marcarComoLida(n.id))}>
                    Marcar como lido
                  </button>
                )}
                <button className="btn-icone" onClick={() => agir(() => notificacoes.excluir(n.id))} aria-label="Excluir aviso">
                  <Icone nome="lixo" tamanho={18} />
                </button>
              </div>
            </li>
          ))}
        </ul>
      )}
    </section>
  )
}
