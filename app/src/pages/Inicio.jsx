import { Link } from 'react-router-dom'
import { equipamentos, horas, manutencoes, pecas } from '../api/recursos'
import { Carregando, Erro, Vazio } from '../components/Estado'
import Icone from '../components/Icone'
import useCarregar from '../components/useCarregar'
import useFila from '../components/useFila'
import ListaManutencoes from '../components/ListaManutencoes'
import { useAuth } from '../context/AuthContext'
import { dataBR, hojeISO, horas as fmtHoras, PESO_PRIORIDADE, quantidade } from '../util/formato'

const EM_ABERTO = ['ABERTA', 'EM_ANDAMENTO']

/** Ordena da mais urgente para a menos urgente e, empatando, da mais antiga para a mais nova. */
export function porUrgencia(a, b) {
  return PESO_PRIORIDADE[a.prioridade] - PESO_PRIORIDADE[b.prioridade] || a.dataAbertura.localeCompare(b.dataAbertura)
}

/** Tela inicial: resumo do dia, diferente para cada perfil. */
export default function Inicio() {
  const { usuario, gestor, mecanico } = useAuth()
  const primeiroNome = usuario.nome.split(' ')[0]

  return (
    <section>
      <div className="titulo-pagina">
        <h1>
          Olá, {primeiroNome}
          <br />
          <small>{dataBR(hojeISO())}</small>
        </h1>
      </div>
      {gestor ? <InicioGestor /> : mecanico ? <InicioMecanico usuario={usuario} /> : <InicioOperador usuario={usuario} />}
    </section>
  )
}

function InicioGestor() {
  const { versao } = useFila()
  const { dados, carregando, erro, recarregar } = useCarregar(
    () => Promise.all([manutencoes.listar(), equipamentos.listar(), pecas.estoqueBaixo()]),
    [versao]
  )
  if (carregando && !dados) return <Carregando />
  if (erro && !dados) return <Erro erro={erro} tentarDeNovo={recarregar} />

  const [lista, frota, estoqueBaixo] = dados
  const abertas = lista.filter((m) => m.status === 'ABERTA')
  const emAndamento = lista.filter((m) => m.status === 'EM_ANDAMENTO')
  const semMecanico = abertas.filter((m) => !m.mecanicoId)
  const atencao = lista.filter((m) => EM_ABERTO.includes(m.status)).sort(porUrgencia).slice(0, 5)

  return (
    <>
      <div className="indicadores">
        <Link to="/manutencoes?status=ABERTA" className="indicador">
          <span>Abertas</span>
          <strong>{abertas.length}</strong>
        </Link>
        <Link to="/manutencoes?status=EM_ANDAMENTO" className="indicador">
          <span>Em andamento</span>
          <strong>{emAndamento.length}</strong>
        </Link>
        <Link to="/equipamentos?status=EM_MANUTENCAO" className="indicador">
          <span>Máquinas paradas</span>
          <strong>
            {frota.filter((e) => e.status === 'EM_MANUTENCAO').length} <small>de {frota.length}</small>
          </strong>
        </Link>
        <Link to="/pecas?filtro=baixo" className={`indicador ${estoqueBaixo.length ? 'indicador-alerta' : ''}`}>
          <span>Peças em falta</span>
          <strong>{estoqueBaixo.length}</strong>
        </Link>
      </div>

      <Atalhos
        itens={[
          { para: '/manutencoes/nova', rotulo: 'Nova manutenção', icone: 'chave', primario: true },
          { para: '/horas/nova', rotulo: 'Lançar horas', icone: 'relogio' },
          { para: '/relatorio', rotulo: 'Relatório', icone: 'grafico' }
        ]}
      />

      {semMecanico.length > 0 && (
        <div className="alerta alerta-aviso" role="status">
          <Icone nome="alerta" tamanho={18} />
          <span>
            {semMecanico.length === 1
              ? '1 manutenção aberta ainda não tem mecânico.'
              : `${semMecanico.length} manutenções abertas ainda não têm mecânico.`}{' '}
            Abra a manutenção e use <strong>Editar</strong> para designar.
          </span>
        </div>
      )}

      <div className="grade-inicio">
        <div className="painel">
          <h2>Precisam de atenção</h2>
          {atencao.length === 0 ? (
            <Vazio>Nenhuma manutenção em aberto.</Vazio>
          ) : (
            <ListaManutencoes lista={atencao} compacta />
          )}
          <Link to="/manutencoes" className="link-mais">
            Ver todas as manutenções <Icone nome="avancar" tamanho={16} />
          </Link>
        </div>

        <div className="painel">
          <h2>Estoque baixo</h2>
          {estoqueBaixo.length === 0 ? (
            <Vazio>Todas as peças estão acima do estoque mínimo.</Vazio>
          ) : (
            <ul className="linha-tempo">
              {estoqueBaixo.map((p) => (
                <li key={p.id}>
                  <div className="cartao-linha">
                    <strong>{p.nome}</strong>
                    <span className="estoque-baixo">
                      {quantidade(p.quantidadeEstoque)} {p.unidade}
                    </span>
                  </div>
                  <small>
                    {p.codigo} · mínimo {quantidade(p.estoqueMinimo)} {p.unidade}
                  </small>
                </li>
              ))}
            </ul>
          )}
        </div>
      </div>
    </>
  )
}

function InicioMecanico({ usuario }) {
  const { dados, carregando, erro, recarregar } = useCarregar(() => manutencoes.listar(), [])
  if (carregando && !dados) return <Carregando />
  if (erro && !dados) return <Erro erro={erro} tentarDeNovo={recarregar} />

  const emAberto = dados.filter((m) => EM_ABERTO.includes(m.status))
  const minhas = emAberto.filter((m) => m.mecanicoId === usuario.id).sort(porUrgencia)
  const semMecanico = emAberto.filter((m) => !m.mecanicoId).sort(porUrgencia)

  return (
    <>
      <div className="indicadores">
        <Link to="/manutencoes?minhas=1" className="indicador">
          <span>Comigo</span>
          <strong>{minhas.length}</strong>
        </Link>
        <Link to="/manutencoes?minhas=1&status=EM_ANDAMENTO" className="indicador">
          <span>Em andamento</span>
          <strong>{minhas.filter((m) => m.status === 'EM_ANDAMENTO').length}</strong>
        </Link>
        <div className={`indicador ${semMecanico.length ? 'indicador-alerta' : ''}`}>
          <span>Sem mecânico</span>
          <strong>{semMecanico.length}</strong>
        </div>
        <Link to="/pecas" className="indicador">
          <span>Consultar</span>
          <strong>Peças</strong>
        </Link>
      </div>

      <div className="grade-inicio">
        <div className="painel">
          <h2>Minhas manutenções</h2>
          {minhas.length === 0 ? <Vazio>Nenhuma manutenção designada para você.</Vazio> : <ListaManutencoes lista={minhas} compacta />}
        </div>
        <div className="painel">
          <h2>Aguardando um mecânico</h2>
          <p className="ajuda">Abra uma delas e toque em “Assumir” para ficar responsável.</p>
          {semMecanico.length === 0 ? <Vazio>Nenhuma.</Vazio> : <ListaManutencoes lista={semMecanico} compacta />}
        </div>
      </div>
    </>
  )
}

function InicioOperador({ usuario }) {
  const { versao, pendentes } = useFila()
  const { dados, carregando, erro, recarregar } = useCarregar(
    () => Promise.all([manutencoes.listar(), horas.listar({ operadorId: usuario.id })]),
    [versao, usuario.id]
  )

  return (
    <>
      <Atalhos
        grandes
        itens={[
          { para: '/manutencoes/nova', rotulo: 'Solicitar manutenção', icone: 'chave', primario: true },
          { para: '/horas/nova', rotulo: 'Lançar horas', icone: 'relogio', primario: true }
        ]}
      />
      {pendentes.length > 0 && (
        <div className="alerta alerta-aviso" role="status">
          <Icone nome="relogio" tamanho={18} />
          <span>
            Você tem {pendentes.length} {pendentes.length === 1 ? 'lançamento guardado' : 'lançamentos guardados'} no
            aparelho. Eles são enviados sozinhos quando a internet voltar.
          </span>
        </div>
      )}

      {carregando && !dados ? (
        <Carregando />
      ) : erro && !dados ? (
        <Erro erro={erro} tentarDeNovo={recarregar} />
      ) : (
        <div className="grade-inicio">
          <div className="painel">
            <h2>Minhas solicitações</h2>
            {(() => {
              const minhas = dados[0].filter((m) => m.solicitanteId === usuario.id).slice(0, 5)
              return minhas.length === 0 ? (
                <Vazio>Você ainda não solicitou manutenções.</Vazio>
              ) : (
                <ListaManutencoes lista={minhas} compacta />
              )
            })()}
            <Link to="/manutencoes" className="link-mais">
              Ver todas <Icone nome="avancar" tamanho={16} />
            </Link>
          </div>
          <div className="painel">
            <h2>Minhas últimas horas</h2>
            {dados[1].length === 0 ? (
              <Vazio>Nenhum lançamento ainda.</Vazio>
            ) : (
              <ul className="linha-tempo">
                {dados[1].slice(0, 5).map((r) => (
                  <li key={r.id}>
                    <div className="cartao-linha">
                      <strong>{r.equipamentoPatrimonio}</strong>
                      <span className="numero">{fmtHoras(r.horas)}</span>
                    </div>
                    <small>
                      {dataBR(r.data)}
                      {r.observacao && ` · ${r.observacao}`}
                    </small>
                  </li>
                ))}
              </ul>
            )}
            <Link to="/horas" className="link-mais">
              Ver todas <Icone nome="avancar" tamanho={16} />
            </Link>
          </div>
        </div>
      )}
    </>
  )
}

function Atalhos({ itens, grandes = false }) {
  return (
    <div className={`atalhos ${grandes ? 'atalhos-grandes' : ''}`}>
      {itens.map((a) => (
        <Link key={a.para} to={a.para} className={`btn ${a.primario ? 'btn-primario' : ''}`}>
          <Icone nome={a.icone} tamanho={grandes ? 26 : 18} /> {a.rotulo}
        </Link>
      ))}
    </div>
  )
}
