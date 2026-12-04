import { useState } from 'react'
import { Link, useNavigate, useSearchParams } from 'react-router-dom'
import { equipamentos, horas, pessoas } from '../api/recursos'
import Campo from '../components/Campo'
import { Carregando, Erro } from '../components/Estado'
import Icone from '../components/Icone'
import useCarregar from '../components/useCarregar'
import { useAuth } from '../context/AuthContext'
import { useAviso } from '../context/AvisoContext'
import { enviarOuEnfileirar } from '../offline/fila'
import { hojeISO, horas as fmtHoras, numero } from '../util/formato'

/**
 * Lançamento de horas de operação. Funciona sem internet: o lançamento fica na fila do
 * aparelho e é enviado depois (o idCliente garante que não será somado duas vezes).
 */
export default function HorasForm() {
  const [params] = useSearchParams()
  const navegar = useNavigate()
  const mostrarAviso = useAviso()
  const { usuario, gestor } = useAuth()
  const [form, setForm] = useState({
    equipamentoId: params.get('equipamento') || '',
    operadorId: gestor ? '' : String(usuario.id),
    data: hojeISO(),
    horas: '',
    observacao: ''
  })
  const [erro, setErro] = useState(null)
  const [enviando, setEnviando] = useState(false)
  const { dados: listas, erro: erroListas, recarregar } = useCarregar(
    () => Promise.all([equipamentos.listar(), gestor ? pessoas.listar('operadores') : Promise.resolve([])]),
    [gestor]
  )
  const [frota, operadores] = listas || [[], []]
  // equipamentos inativos não recebem horas
  const disponiveis = frota.filter((eq) => eq.status !== 'INATIVO')
  const escolhido = frota.find((eq) => String(eq.id) === form.equipamentoId)

  const mudar = (e) => setForm({ ...form, [e.target.name]: e.target.value })

  async function enviar(e) {
    e.preventDefault()
    setErro(null)
    setEnviando(true)
    const corpo = {
      equipamentoId: form.equipamentoId ? Number(form.equipamentoId) : null,
      operadorId: form.operadorId ? Number(form.operadorId) : null,
      data: form.data || null,
      horas: form.horas === '' ? null : Number(form.horas),
      observacao: form.observacao.trim() || null
    }
    try {
      const r = await enviarOuEnfileirar(horas.caminhoLancar, corpo, {
        tipo: 'horas',
        descricao: `${escolhido?.patrimonio ?? 'Equipamento'}: ${fmtHoras(corpo.horas)}`
      })
      if (r.enfileirado) {
        mostrarAviso('Sem internet: as horas ficaram guardadas e serão enviadas quando a conexão voltar.', 'alerta')
      } else {
        mostrarAviso(`${fmtHoras(corpo.horas)} lançadas no ${r.dados.equipamentoPatrimonio}.`)
      }
      navegar('/horas', { replace: true })
    } catch (err) {
      setErro(err)
      setEnviando(false)
    }
  }

  if (!listas && !erroListas) return <Carregando />

  const c = erro?.campos || {}
  return (
    <section className="pagina-form">
      <Link to="/horas" className="voltar">
        <Icone nome="voltar" tamanho={18} /> Horas
      </Link>
      <h1>Lançar horas</h1>

      {erroListas && !listas && <Erro erro={erroListas} tentarDeNovo={recarregar} />}

      <form className="painel" onSubmit={enviar} noValidate>
        <Campo
          rotulo="Equipamento"
          nome="equipamentoId"
          erro={c.equipamentoId}
          dica={escolhido && `Horímetro atual: ${numero(escolhido.horimetro, 1)} h`}
        >
          {(props) => (
            <select {...props} value={form.equipamentoId} onChange={mudar}>
              <option value="">Escolha o equipamento</option>
              {disponiveis.map((eq) => (
                <option key={eq.id} value={eq.id}>
                  {eq.patrimonio} · {eq.tipo} {eq.marca} {eq.modelo}
                </option>
              ))}
            </select>
          )}
        </Campo>

        {gestor && (
          <Campo rotulo="Operador" nome="operadorId" erro={c.operadorId}>
            {(props) => (
              <select {...props} value={form.operadorId} onChange={mudar}>
                <option value="">Escolha o operador</option>
                {operadores
                  .filter((o) => o.ativo)
                  .map((o) => (
                    <option key={o.id} value={o.id}>
                      {o.nome} ({o.matricula})
                    </option>
                  ))}
              </select>
            )}
          </Campo>
        )}

        <div className="form-grade form-grade-2">
          <Campo
            rotulo="Horas trabalhadas"
            nome="horas"
            type="number"
            inputMode="decimal"
            min="0.1"
            max="24"
            step="0.1"
            placeholder="0,0"
            value={form.horas}
            onChange={mudar}
            erro={c.horas}
          />
          <Campo rotulo="Data" nome="data" type="date" max={hojeISO()} value={form.data} onChange={mudar} erro={c.data} />
        </div>

        <Campo
          rotulo="Observação (opcional)"
          nome="observacao"
          value={form.observacao}
          onChange={mudar}
          erro={c.observacao}
          placeholder="Ex.: Gradagem do talhão 3"
          maxLength={255}
        />

        {erro && !Object.keys(c).length && <Erro erro={erro} />}

        <div className="form-rodape">
          <button className="btn btn-primario" disabled={enviando}>
            {enviando ? 'Salvando...' : 'Lançar horas'}
          </button>
        </div>
      </form>
    </section>
  )
}
