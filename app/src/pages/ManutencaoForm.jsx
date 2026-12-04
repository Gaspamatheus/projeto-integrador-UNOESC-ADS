import { useEffect, useState } from 'react'
import { Link, useNavigate, useParams, useSearchParams } from 'react-router-dom'
import { equipamentos, manutencoes, pessoas } from '../api/recursos'
import Campo from '../components/Campo'
import { Carregando, Erro } from '../components/Estado'
import Icone from '../components/Icone'
import useCarregar from '../components/useCarregar'
import { useAuth } from '../context/AuthContext'
import { useAviso } from '../context/AvisoContext'
import { enviarOuEnfileirar } from '../offline/fila'
import { hojeISO, PRIORIDADE, TIPO_MANUTENCAO } from '../util/formato'

const VAZIO = { equipamentoId: '', mecanicoId: '', tipo: 'CORRETIVA', prioridade: 'MEDIA', descricao: '', dataPrevista: '' }

/**
 * Abrir (todos os perfis) ou editar (só gestor) uma manutenção.
 * A abertura funciona sem internet: a solicitação fica na fila do aparelho e é enviada depois.
 */
export default function ManutencaoForm() {
  const { id } = useParams()
  const edicao = Boolean(id)
  const [params] = useSearchParams()
  const navegar = useNavigate()
  const mostrarAviso = useAviso()
  const { usuario, gestor } = useAuth()
  const [form, setForm] = useState({ ...VAZIO, equipamentoId: params.get('equipamento') || '' })
  const [erro, setErro] = useState(null)
  const [enviando, setEnviando] = useState(false)

  // listas para os selects; o mecânico só é escolhido pelo gestor
  const { dados: listas, erro: erroListas, recarregar } = useCarregar(
    () =>
      Promise.all([
        equipamentos.listar(),
        gestor ? pessoas.listar('mecanicos') : Promise.resolve([]),
        edicao ? manutencoes.buscar(id) : Promise.resolve(null)
      ]),
    [id, gestor]
  )
  const [frota, mecanicos, atual] = listas || [[], [], null]

  useEffect(() => {
    if (atual) {
      setForm({
        equipamentoId: String(atual.equipamentoId),
        mecanicoId: atual.mecanicoId ? String(atual.mecanicoId) : '',
        tipo: atual.tipo,
        prioridade: atual.prioridade,
        descricao: atual.descricao,
        dataPrevista: atual.dataPrevista || ''
      })
    }
  }, [atual])

  const mudar = (e) => setForm({ ...form, [e.target.name]: e.target.value })

  async function enviar(e) {
    e.preventDefault()
    setErro(null)
    setEnviando(true)
    const comum = {
      mecanicoId: form.mecanicoId ? Number(form.mecanicoId) : null,
      tipo: form.tipo,
      prioridade: form.prioridade,
      descricao: form.descricao,
      dataPrevista: form.dataPrevista || null
    }
    try {
      if (edicao) {
        await manutencoes.atualizar(id, comum)
        mostrarAviso('Manutenção atualizada.')
        navegar(`/manutencoes/${id}`, { replace: true })
        return
      }
      const equipamento = frota.find((eq) => String(eq.id) === form.equipamentoId)
      const r = await enviarOuEnfileirar(
        manutencoes.caminhoAbrir,
        { ...comum, equipamentoId: form.equipamentoId ? Number(form.equipamentoId) : null, solicitanteId: usuario.id },
        { tipo: 'manutencao', descricao: `${equipamento?.patrimonio ?? 'Equipamento'}: ${form.descricao.slice(0, 60)}` }
      )
      if (r.enfileirado) {
        mostrarAviso('Sem internet: a solicitação ficou guardada e será enviada quando a conexão voltar.', 'alerta')
        navegar('/manutencoes', { replace: true })
      } else {
        mostrarAviso(`Manutenção nº ${r.dados.id} aberta.`)
        navegar(`/manutencoes/${r.dados.id}`, { replace: true })
      }
    } catch (err) {
      setErro(err)
      setEnviando(false)
    }
  }

  if (!listas && !erroListas) return <Carregando />

  const c = erro?.campos || {}
  // equipamentos inativos não recebem manutenção
  const disponiveis = frota.filter((eq) => eq.status !== 'INATIVO')
  const mecanicosAtivos = mecanicos.filter((p) => p.ativo || String(p.id) === form.mecanicoId)

  return (
    <section className="pagina-form">
      <Link to={edicao ? `/manutencoes/${id}` : '/manutencoes'} className="voltar">
        <Icone nome="voltar" tamanho={18} /> Voltar
      </Link>
      <h1>{edicao ? `Editar manutenção nº ${id}` : gestor ? 'Nova manutenção' : 'Solicitar manutenção'}</h1>

      {erroListas && !listas && <Erro erro={erroListas} tentarDeNovo={recarregar} />}

      <form className="painel" onSubmit={enviar} noValidate>
        <Campo
          rotulo="Equipamento"
          nome="equipamentoId"
          erro={c.equipamentoId}
          dica={edicao ? 'O equipamento não muda depois da abertura.' : undefined}
        >
          {(props) => (
            <select {...props} value={form.equipamentoId} onChange={mudar} disabled={edicao} required>
              <option value="">Escolha o equipamento</option>
              {(edicao ? frota : disponiveis).map((eq) => (
                <option key={eq.id} value={eq.id}>
                  {eq.patrimonio} · {eq.tipo} {eq.marca} {eq.modelo}
                </option>
              ))}
            </select>
          )}
        </Campo>

        <Campo
          rotulo="O que precisa ser feito?"
          nome="descricao"
          erro={c.descricao}
          dica="Descreva o problema ou o serviço (ex.: vazamento de óleo no comando hidráulico)."
        >
          {(props) => <textarea {...props} rows={4} maxLength={5000} value={form.descricao} onChange={mudar} />}
        </Campo>

        <div className="form-grade">
          <Campo rotulo="Tipo" nome="tipo" erro={c.tipo}>
            {(props) => (
              <div className="segmentado" role="radiogroup" id={props.id}>
                {Object.entries(TIPO_MANUTENCAO).map(([valor, rotulo]) => (
                  <label key={valor} className={form.tipo === valor ? 'ativo' : ''}>
                    <input type="radio" name="tipo" value={valor} checked={form.tipo === valor} onChange={mudar} />
                    {rotulo}
                  </label>
                ))}
              </div>
            )}
          </Campo>

          <Campo rotulo="Prioridade" nome="prioridade" erro={c.prioridade}>
            {(props) => (
              <select {...props} value={form.prioridade} onChange={mudar}>
                {Object.entries(PRIORIDADE).map(([valor, rotulo]) => (
                  <option key={valor} value={valor}>
                    {rotulo}
                  </option>
                ))}
              </select>
            )}
          </Campo>

          <Campo
            rotulo="Data prevista (opcional)"
            nome="dataPrevista"
            type="date"
            min={edicao ? undefined : hojeISO()}
            value={form.dataPrevista}
            onChange={mudar}
            erro={c.dataPrevista}
          />

          {gestor && (
            <Campo
              rotulo="Mecânico responsável"
              nome="mecanicoId"
              erro={c.mecanicoId}
              dica="Pode ficar em branco e ser definido depois. É obrigatório para iniciar."
            >
              {(props) => (
                <select {...props} value={form.mecanicoId} onChange={mudar}>
                  <option value="">Sem mecânico por enquanto</option>
                  {mecanicosAtivos.map((p) => (
                    <option key={p.id} value={p.id}>
                      {p.nome}
                      {p.especialidade ? ` · ${p.especialidade}` : ''}
                    </option>
                  ))}
                </select>
              )}
            </Campo>
          )}
        </div>

        {erro && !Object.keys(c).length && <Erro erro={erro} />}

        <div className="form-rodape">
          <button className="btn btn-primario" disabled={enviando}>
            {enviando ? 'Salvando...' : edicao ? 'Salvar alterações' : gestor ? 'Abrir manutenção' : 'Enviar solicitação'}
          </button>
        </div>
      </form>
    </section>
  )
}
