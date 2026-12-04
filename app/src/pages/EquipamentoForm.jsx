import { useEffect, useState } from 'react'
import { Link, useNavigate, useParams } from 'react-router-dom'
import { equipamentos } from '../api/recursos'
import Campo from '../components/Campo'
import { Carregando, Erro } from '../components/Estado'
import Icone from '../components/Icone'
import useCarregar from '../components/useCarregar'
import { useAviso } from '../context/AvisoContext'

const VAZIO = { patrimonio: '', tipo: '', marca: '', modelo: '', ano: '', horimetro: '0' }
const TIPOS = ['Trator', 'Colheitadeira', 'Pulverizador', 'Plantadeira', 'Semeadora', 'Grade', 'Caminhão', 'Distribuidor']

/** Cadastro e edição de equipamento (gestor). */
export default function EquipamentoForm() {
  const { id } = useParams()
  const edicao = Boolean(id)
  const navegar = useNavigate()
  const mostrarAviso = useAviso()
  const [form, setForm] = useState(VAZIO)
  const [erro, setErro] = useState(null)
  const [enviando, setEnviando] = useState(false)
  const { dados: atual, carregando, erro: erroCarga } = useCarregar(
    () => (edicao ? equipamentos.buscar(id) : Promise.resolve(null)),
    [id]
  )

  useEffect(() => {
    if (atual) {
      setForm({
        patrimonio: atual.patrimonio,
        tipo: atual.tipo,
        marca: atual.marca,
        modelo: atual.modelo,
        ano: String(atual.ano),
        horimetro: String(atual.horimetro)
      })
    }
  }, [atual])

  const mudar = (e) => setForm({ ...form, [e.target.name]: e.target.value })

  async function enviar(e) {
    e.preventDefault()
    setErro(null)
    setEnviando(true)
    const corpo = {
      ...form,
      ano: form.ano === '' ? null : Number(form.ano),
      horimetro: form.horimetro === '' ? null : Number(form.horimetro)
    }
    try {
      const salvo = edicao ? await equipamentos.atualizar(id, corpo) : await equipamentos.criar(corpo)
      mostrarAviso(edicao ? 'Equipamento atualizado.' : 'Equipamento cadastrado.')
      navegar(`/equipamentos/${salvo.id}`, { replace: true })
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
      <Link to={edicao ? `/equipamentos/${id}` : '/equipamentos'} className="voltar">
        <Icone nome="voltar" tamanho={18} /> Voltar
      </Link>
      <h1>{edicao ? `Editar ${atual?.patrimonio ?? 'equipamento'}` : 'Novo equipamento'}</h1>

      <form className="painel" onSubmit={enviar} noValidate>
        <div className="form-grade">
          <Campo rotulo="Patrimônio" nome="patrimonio" value={form.patrimonio} onChange={mudar} erro={c.patrimonio} placeholder="PAT-0005" maxLength={30} />
          <Campo rotulo="Tipo" nome="tipo" value={form.tipo} onChange={mudar} erro={c.tipo} list="tipos-equipamento" maxLength={50} />
          <Campo rotulo="Marca" nome="marca" value={form.marca} onChange={mudar} erro={c.marca} maxLength={50} />
          <Campo rotulo="Modelo" nome="modelo" value={form.modelo} onChange={mudar} erro={c.modelo} maxLength={80} />
          <Campo rotulo="Ano" nome="ano" type="number" inputMode="numeric" min="1950" max="2100" value={form.ano} onChange={mudar} erro={c.ano} />
          <Campo
            rotulo="Horímetro (h)"
            nome="horimetro"
            type="number"
            inputMode="decimal"
            min="0"
            step="0.1"
            value={form.horimetro}
            onChange={mudar}
            erro={c.horimetro}
            dica="Depois do cadastro, sobe sozinho com os lançamentos de horas."
          />
        </div>
        <datalist id="tipos-equipamento">
          {TIPOS.map((t) => (
            <option key={t} value={t} />
          ))}
        </datalist>

        {erro && !Object.keys(c).length && <Erro erro={erro} />}

        <div className="form-rodape">
          <button className="btn btn-primario" disabled={enviando}>
            {enviando ? 'Salvando...' : edicao ? 'Salvar alterações' : 'Cadastrar'}
          </button>
        </div>
      </form>
    </section>
  )
}
