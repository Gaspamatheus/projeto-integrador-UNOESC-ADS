import { useEffect, useState } from 'react'
import { Link, useNavigate, useParams } from 'react-router-dom'
import { pecas } from '../api/recursos'
import Campo from '../components/Campo'
import { Carregando, Erro } from '../components/Estado'
import Icone from '../components/Icone'
import useCarregar from '../components/useCarregar'
import { useAviso } from '../context/AvisoContext'

const VAZIO = {
  codigo: '',
  nome: '',
  fabricante: '',
  unidade: 'UN',
  estoqueMinimo: '0',
  quantidadeEstoque: '0',
  localizacao: ''
}
const UNIDADES = ['UN', 'L', 'KG', 'M', 'CX', 'JG', 'PC']

/** Cadastro, edição e exclusão de peça (gestor). */
export default function PecaForm() {
  const { id } = useParams()
  const edicao = Boolean(id)
  const navegar = useNavigate()
  const mostrarAviso = useAviso()
  const [form, setForm] = useState(VAZIO)
  const [erro, setErro] = useState(null)
  const [enviando, setEnviando] = useState(false)
  const { dados: atual, carregando, erro: erroCarga } = useCarregar(
    () => (edicao ? pecas.buscar(id) : Promise.resolve(null)),
    [id]
  )

  useEffect(() => {
    if (atual) {
      setForm({
        codigo: atual.codigo,
        nome: atual.nome,
        fabricante: atual.fabricante || '',
        unidade: atual.unidade,
        estoqueMinimo: String(atual.estoqueMinimo),
        quantidadeEstoque: String(atual.quantidadeEstoque),
        localizacao: atual.localizacao || ''
      })
    }
  }, [atual])

  const mudar = (e) => setForm({ ...form, [e.target.name]: e.target.value })
  const numeroOuNulo = (v) => (v === '' ? null : Number(v))

  async function enviar(e) {
    e.preventDefault()
    setErro(null)
    setEnviando(true)
    const corpo = {
      ...form,
      estoqueMinimo: numeroOuNulo(form.estoqueMinimo),
      quantidadeEstoque: numeroOuNulo(form.quantidadeEstoque)
    }
    try {
      if (edicao) await pecas.atualizar(id, corpo)
      else await pecas.criar(corpo)
      mostrarAviso(edicao ? 'Peça atualizada.' : 'Peça cadastrada.')
      navegar('/pecas', { replace: true })
    } catch (err) {
      setErro(err)
      setEnviando(false)
    }
  }

  async function excluir() {
    if (!window.confirm(`Excluir a peça ${atual.codigo}? Essa ação não pode ser desfeita.`)) return
    setEnviando(true)
    setErro(null)
    try {
      await pecas.excluir(id)
      mostrarAviso('Peça excluída.')
      navegar('/pecas', { replace: true })
    } catch (err) {
      setErro(err)
      setEnviando(false)
    }
  }

  if (edicao && carregando) return <Carregando />
  if (erroCarga) return <Erro erro={erroCarga} />

  const c = erro?.campos || {}
  return (
    <section className="pagina-form">
      <Link to="/pecas" className="voltar">
        <Icone nome="voltar" tamanho={18} /> Peças
      </Link>
      <h1>{edicao ? `Editar ${atual?.codigo ?? 'peça'}` : 'Nova peça'}</h1>

      <form className="painel" onSubmit={enviar} noValidate>
        <div className="form-grade">
          <Campo rotulo="Código" nome="codigo" value={form.codigo} onChange={mudar} erro={c.codigo} maxLength={30} />
          <Campo rotulo="Nome" nome="nome" value={form.nome} onChange={mudar} erro={c.nome} maxLength={100} />
          <Campo rotulo="Fabricante (opcional)" nome="fabricante" value={form.fabricante} onChange={mudar} erro={c.fabricante} maxLength={80} />
          <Campo rotulo="Unidade" nome="unidade" erro={c.unidade}>
            {(props) => (
              <select {...props} value={form.unidade} onChange={mudar}>
                {UNIDADES.concat(UNIDADES.includes(form.unidade) ? [] : [form.unidade]).map((u) => (
                  <option key={u} value={u}>
                    {u}
                  </option>
                ))}
              </select>
            )}
          </Campo>
          <Campo
            rotulo="Quantidade em estoque"
            nome="quantidadeEstoque"
            type="number"
            inputMode="decimal"
            min="0"
            step="0.01"
            value={form.quantidadeEstoque}
            onChange={mudar}
            erro={c.quantidadeEstoque}
            dica="As peças usadas nas manutenções são baixadas daqui automaticamente."
          />
          <Campo
            rotulo="Estoque mínimo"
            nome="estoqueMinimo"
            type="number"
            inputMode="decimal"
            min="0"
            step="0.01"
            value={form.estoqueMinimo}
            onChange={mudar}
            erro={c.estoqueMinimo}
            dica="No mínimo ou abaixo, a peça aparece como estoque baixo."
          />
          <Campo rotulo="Localização (opcional)" nome="localizacao" value={form.localizacao} onChange={mudar} erro={c.localizacao} placeholder="Almoxarifado A, prateleira 3" maxLength={80} />
        </div>

        {erro && !Object.keys(c).length && <Erro erro={erro} />}

        <div className="form-rodape">
          {edicao && (
            <button type="button" className="btn btn-perigo" onClick={excluir} disabled={enviando}>
              <Icone nome="lixo" tamanho={18} /> Excluir
            </button>
          )}
          <button className="btn btn-primario" disabled={enviando}>
            {enviando ? 'Salvando...' : edicao ? 'Salvar alterações' : 'Cadastrar'}
          </button>
        </div>
      </form>
    </section>
  )
}
