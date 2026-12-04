import { useState } from 'react'
import { Link, useNavigate, useParams } from 'react-router-dom'
import { itens, manutencoes, pecas } from '../api/recursos'
import Campo from '../components/Campo'
import { Carregando, Erro, Vazio } from '../components/Estado'
import Icone from '../components/Icone'
import { estaAtrasada } from '../components/ListaManutencoes'
import { SeloPrioridade, SeloStatus, SeloTipo } from '../components/Selos'
import useCarregar from '../components/useCarregar'
import { useAuth } from '../context/AuthContext'
import { useAviso } from '../context/AvisoContext'
import { dataBR, dataHoraBR, moeda, PERFIL, quantidade, TIPO_ITEM } from '../util/formato'

/**
 * Detalhe de uma manutenção: dados, mudança de status, peças e serviços.
 * Quem pode mexer: o gestor, ou o mecânico responsável. O operador só acompanha.
 */
export default function ManutencaoDetalhe() {
  const { id } = useParams()
  const navegar = useNavigate()
  const mostrarAviso = useAviso()
  const { usuario, gestor, mecanico } = useAuth()
  const { dados: m, carregando, erro, recarregar } = useCarregar(() => manutencoes.buscar(id), [id])
  const [acao, setAcao] = useState(null) // ação em andamento (desabilita os botões)
  const [erroAcao, setErroAcao] = useState(null)
  const [adicionando, setAdicionando] = useState(false)

  if (carregando && !m) return <Carregando />
  if (erro && !m) return <Erro erro={erro} tentarDeNovo={recarregar} />

  const finalizada = m.status === 'CONCLUIDA' || m.status === 'CANCELADA'
  const souResponsavel = mecanico && m.mecanicoId === usuario.id
  const podeOperar = !finalizada && (gestor || souResponsavel)
  const podeAssumir = mecanico && !finalizada && !m.mecanicoId

  async function executar(nome, fn, mensagem) {
    setAcao(nome)
    setErroAcao(null)
    try {
      await fn()
      if (mensagem) mostrarAviso(mensagem)
      recarregar()
    } catch (e) {
      setErroAcao(e)
    } finally {
      setAcao(null)
    }
  }

  const mudarStatus = (status, mensagem) => executar(status, () => manutencoes.alterarStatus(m.id, status), mensagem)

  function cancelar() {
    if (window.confirm('Cancelar esta manutenção? As peças lançadas voltam para o estoque.')) {
      mudarStatus('CANCELADA', 'Manutenção cancelada.')
    }
  }

  function assumir() {
    executar(
      'assumir',
      () =>
        manutencoes.atualizar(m.id, {
          mecanicoId: usuario.id,
          tipo: m.tipo,
          descricao: m.descricao,
          dataPrevista: m.dataPrevista,
          prioridade: m.prioridade
        }),
      'Agora você é o mecânico responsável.'
    )
  }

  async function excluir() {
    if (!window.confirm(`Excluir a manutenção nº ${m.id}? Essa ação não pode ser desfeita.`)) return
    setAcao('excluir')
    try {
      await manutencoes.excluir(m.id)
      mostrarAviso('Manutenção excluída.')
      navegar('/manutencoes', { replace: true })
    } catch (e) {
      setErroAcao(e)
      setAcao(null)
    }
  }

  function removerItem(item) {
    if (!window.confirm(`Remover "${item.descricao}"?${item.tipoItem === 'PECA' ? ' A peça volta para o estoque.' : ''}`)) return
    executar('item', () => itens.remover(m.id, item.id), 'Item removido.')
  }

  return (
    <section>
      <Link to="/manutencoes" className="voltar">
        <Icone nome="voltar" tamanho={18} /> Manutenções
      </Link>
      <div className="titulo-pagina">
        <h1>
          Manutenção nº {m.id}
          <br />
          <small>
            <Link to={`/equipamentos/${m.equipamentoId}`}>{m.equipamentoPatrimonio}</Link> · {m.equipamentoModelo}
          </small>
        </h1>
        <span className="selos">
          <SeloStatus status={m.status} />
          <SeloPrioridade prioridade={m.prioridade} />
        </span>
      </div>

      <Erro erro={erroAcao} />

      <div className="acoes">
        {podeOperar && m.status === 'ABERTA' && (
          <button
            className="btn btn-primario"
            onClick={() => mudarStatus('EM_ANDAMENTO', 'Manutenção iniciada.')}
            disabled={Boolean(acao) || !m.mecanicoId}
            title={!m.mecanicoId ? 'Designe um mecânico antes de iniciar' : undefined}
          >
            <Icone nome="play" tamanho={18} /> Iniciar
          </button>
        )}
        {podeOperar && m.status === 'EM_ANDAMENTO' && (
          <button
            className="btn btn-primario"
            onClick={() => mudarStatus('CONCLUIDA', 'Manutenção concluída. O solicitante foi avisado.')}
            disabled={Boolean(acao)}
          >
            <Icone nome="check" tamanho={18} /> Concluir
          </button>
        )}
        {podeAssumir && (
          <button className="btn btn-primario" onClick={assumir} disabled={Boolean(acao)}>
            <Icone nome="mao" tamanho={18} /> Assumir
          </button>
        )}
        {gestor && !finalizada && (
          <Link to={`/manutencoes/${m.id}/editar`} className="btn">
            <Icone nome="editar" tamanho={18} /> Editar
          </Link>
        )}
        {podeOperar && (
          <button className="btn btn-perigo" onClick={cancelar} disabled={Boolean(acao)}>
            <Icone nome="fechar" tamanho={18} /> Cancelar
          </button>
        )}
        {gestor && (m.status === 'ABERTA' || m.status === 'CANCELADA') && (
          <button className="btn btn-perigo" onClick={excluir} disabled={Boolean(acao)}>
            <Icone nome="lixo" tamanho={18} /> Excluir
          </button>
        )}
      </div>
      {podeOperar && m.status === 'ABERTA' && !m.mecanicoId && (
        <p className="ajuda">
          Para iniciar, a manutenção precisa de um mecânico responsável
          {gestor ? ' (use Editar para designar).' : '.'}
        </p>
      )}

      <div className="grade-detalhe">
        <div className="painel">
          <dl className="dados">
            <div>
              <dt>Tipo</dt>
              <dd>
                <SeloTipo tipo={m.tipo} />
              </dd>
            </div>
            <div>
              <dt>Mecânico</dt>
              <dd>
                {m.mecanicoNome || <span className="suave">Não designado</span>}
                {souResponsavel && <span className="selo selo-voce">você</span>}
              </dd>
            </div>
            <div>
              <dt>Solicitante</dt>
              <dd>
                {m.solicitanteNome} <small className="suave">({PERFIL[m.solicitantePerfil]})</small>
              </dd>
            </div>
            <div>
              <dt>Custo total</dt>
              <dd>{moeda(m.custoTotal)}</dd>
            </div>
            <div>
              <dt>Abertura</dt>
              <dd>{dataHoraBR(m.dataAbertura)}</dd>
            </div>
            <div>
              <dt>Previsão</dt>
              <dd className={estaAtrasada(m) ? 'atrasada' : ''}>
                {dataBR(m.dataPrevista)}
                {estaAtrasada(m) && ' (atrasada)'}
              </dd>
            </div>
            <div>
              <dt>Conclusão</dt>
              <dd>{dataHoraBR(m.dataConclusao)}</dd>
            </div>
          </dl>
          <p className="obs">{m.descricao}</p>
        </div>

        <div className="painel painel-itens">
          <div className="cartao-linha">
            <h2>Peças e serviços</h2>
            {podeOperar && !adicionando && (
              <button className="btn btn-pequeno" onClick={() => setAdicionando(true)}>
                <Icone nome="mais" tamanho={16} /> Adicionar
              </button>
            )}
          </div>

          {adicionando && (
            <ItemForm
              manutencaoId={m.id}
              aoSalvar={() => {
                setAdicionando(false)
                mostrarAviso('Item adicionado.')
                recarregar()
              }}
              aoCancelar={() => setAdicionando(false)}
            />
          )}

          {m.itens.length === 0 ? (
            <Vazio>Nenhuma peça ou serviço lançado.</Vazio>
          ) : (
            <ul className="linha-tempo itens">
              {m.itens.map((item) => (
                <li key={item.id}>
                  <div className="cartao-linha">
                    <strong>{item.descricao}</strong>
                    <span className="linha-acoes">
                      <span className="numero">{moeda(item.valorTotal)}</span>
                      {podeOperar && (
                        <button
                          className="btn-icone"
                          onClick={() => removerItem(item)}
                          disabled={Boolean(acao)}
                          aria-label={`Remover ${item.descricao}`}
                        >
                          <Icone nome="lixo" tamanho={18} />
                        </button>
                      )}
                    </span>
                  </div>
                  <small>
                    {TIPO_ITEM[item.tipoItem]}
                    {item.pecaCodigo && ` ${item.pecaCodigo}`} · {quantidade(item.quantidade)} × {moeda(item.valorUnitario)}
                  </small>
                </li>
              ))}
              <li className="total-linha">
                <span>Total</span>
                <strong>{moeda(m.custoTotal)}</strong>
              </li>
            </ul>
          )}
        </div>
      </div>
    </section>
  )
}

const ITEM_VAZIO = { tipoItem: 'PECA', pecaId: '', descricao: '', quantidade: '1', valorUnitario: '' }

/** Formulário para lançar uma peça (baixa do estoque) ou um serviço (mão de obra, terceiros). */
function ItemForm({ manutencaoId, aoSalvar, aoCancelar }) {
  const [form, setForm] = useState(ITEM_VAZIO)
  const [erro, setErro] = useState(null)
  const [enviando, setEnviando] = useState(false)
  const { dados: listaPecas } = useCarregar(() => pecas.listar(), [])
  const peca = listaPecas?.find((p) => String(p.id) === String(form.pecaId))

  const mudar = (e) => setForm({ ...form, [e.target.name]: e.target.value })

  async function enviar(e) {
    e.preventDefault()
    setErro(null)
    setEnviando(true)
    const ehPeca = form.tipoItem === 'PECA'
    try {
      await itens.adicionar(manutencaoId, {
        tipoItem: form.tipoItem,
        pecaId: ehPeca && form.pecaId ? Number(form.pecaId) : null,
        descricao: form.descricao.trim() || null,
        quantidade: form.quantidade === '' ? null : Number(form.quantidade),
        valorUnitario: form.valorUnitario === '' ? null : Number(form.valorUnitario)
      })
      aoSalvar()
    } catch (err) {
      setErro(err)
      setEnviando(false)
    }
  }

  const c = erro?.campos || {}
  return (
    <form className="form-item" onSubmit={enviar} noValidate>
      <div className="segmentado" role="radiogroup" aria-label="Tipo do item">
        {Object.entries(TIPO_ITEM).map(([valor, rotulo]) => (
          <label key={valor} className={form.tipoItem === valor ? 'ativo' : ''}>
            <input type="radio" name="tipoItem" value={valor} checked={form.tipoItem === valor} onChange={mudar} />
            {rotulo}
          </label>
        ))}
      </div>

      {form.tipoItem === 'PECA' ? (
        <Campo
          rotulo="Peça"
          nome="pecaId"
          erro={c.pecaId}
          dica={peca && `Em estoque: ${quantidade(peca.quantidadeEstoque)} ${peca.unidade}`}
        >
          {(props) => (
            <select {...props} value={form.pecaId} onChange={mudar} required>
              <option value="">{listaPecas ? 'Escolha a peça' : 'Carregando peças...'}</option>
              {listaPecas?.map((p) => (
                <option key={p.id} value={p.id} disabled={Number(p.quantidadeEstoque) <= 0}>
                  {p.codigo} · {p.nome} ({quantidade(p.quantidadeEstoque)} {p.unidade})
                </option>
              ))}
            </select>
          )}
        </Campo>
      ) : (
        <Campo
          rotulo="Descrição do serviço"
          nome="descricao"
          value={form.descricao}
          onChange={mudar}
          erro={c.descricao}
          placeholder="Ex.: Mão de obra - 2 h"
          maxLength={150}
        />
      )}

      <div className="form-grade form-grade-2">
        <Campo
          rotulo={form.tipoItem === 'PECA' ? `Quantidade${peca ? ` (${peca.unidade})` : ''}` : 'Quantidade (h ou un.)'}
          nome="quantidade"
          type="number"
          inputMode="decimal"
          min="0.01"
          step="0.01"
          value={form.quantidade}
          onChange={mudar}
          erro={c.quantidade}
        />
        <Campo
          rotulo="Valor unitário (R$)"
          nome="valorUnitario"
          type="number"
          inputMode="decimal"
          min="0"
          step="0.01"
          value={form.valorUnitario}
          onChange={mudar}
          erro={c.valorUnitario}
        />
      </div>

      {erro && !Object.keys(c).length && <Erro erro={erro} />}

      <div className="form-rodape">
        <button type="button" className="btn" onClick={aoCancelar} disabled={enviando}>
          Cancelar
        </button>
        <button className="btn btn-primario" disabled={enviando}>
          {enviando ? 'Salvando...' : 'Adicionar item'}
        </button>
      </div>
    </form>
  )
}
