import { useEffect, useState } from 'react'
import { Link, Navigate, useNavigate, useParams } from 'react-router-dom'
import { pessoas, TIPOS_PESSOA } from '../api/recursos'
import Campo from '../components/Campo'
import { Carregando, Erro } from '../components/Estado'
import Icone from '../components/Icone'
import useCarregar from '../components/useCarregar'
import { useAuth } from '../context/AuthContext'
import { useAviso } from '../context/AvisoContext'

const VAZIO = { nome: '', email: '', senha: '', matricula: '', especialidade: '', registroProfissional: '', ativo: true }

/** Cadastro e edição de gestor, operador ou mecânico (o tipo vem da rota). */
export default function PessoaForm() {
  const { tipo, id } = useParams()
  const config = TIPOS_PESSOA[tipo]
  const edicao = Boolean(id)
  const navegar = useNavigate()
  const mostrarAviso = useAviso()
  const { usuario } = useAuth()
  const [form, setForm] = useState(VAZIO)
  const [erro, setErro] = useState(null)
  const [enviando, setEnviando] = useState(false)
  const { dados: atual, carregando, erro: erroCarga } = useCarregar(
    () => (edicao && config ? pessoas.buscar(tipo, id) : Promise.resolve(null)),
    [tipo, id]
  )

  useEffect(() => {
    if (atual) {
      setForm({
        nome: atual.nome,
        email: atual.email,
        senha: '',
        matricula: atual.matricula || '',
        especialidade: atual.especialidade || '',
        registroProfissional: atual.registroProfissional || '',
        ativo: atual.ativo
      })
    }
  }, [atual])

  if (!config) return <Navigate to="/pessoas/operadores" replace />

  const mudar = (e) => {
    const { name, type, checked, value } = e.target
    setForm({ ...form, [name]: type === 'checkbox' ? checked : value })
  }
  const souEu = edicao && Number(id) === usuario.id

  async function enviar(e) {
    e.preventDefault()
    setErro(null)
    setEnviando(true)
    // cada perfil tem seus campos; senha vazia na edição mantém a senha atual
    const corpo = { nome: form.nome, email: form.email, senha: form.senha || null, ativo: form.ativo }
    if (tipo === 'operadores') corpo.matricula = form.matricula
    if (tipo === 'mecanicos') {
      corpo.especialidade = form.especialidade || null
      corpo.registroProfissional = form.registroProfissional
    }
    try {
      if (edicao) await pessoas.atualizar(tipo, id, corpo)
      else await pessoas.criar(tipo, corpo)
      mostrarAviso(edicao ? 'Cadastro atualizado.' : `${config.singular} cadastrado(a).`)
      navegar(`/pessoas/${tipo}`, { replace: true })
    } catch (err) {
      setErro(err)
      setEnviando(false)
    }
  }

  async function excluir() {
    if (!window.confirm(`Excluir ${atual.nome}? Essa ação não pode ser desfeita.`)) return
    setEnviando(true)
    setErro(null)
    try {
      await pessoas.excluir(tipo, id)
      mostrarAviso('Cadastro excluído.')
      navegar(`/pessoas/${tipo}`, { replace: true })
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
      <Link to={`/pessoas/${tipo}`} className="voltar">
        <Icone nome="voltar" tamanho={18} /> {config.plural}
      </Link>
      <h1>{edicao ? `Editar ${atual?.nome ?? config.singular.toLowerCase()}` : `Novo ${config.singular.toLowerCase()}`}</h1>

      <form className="painel" onSubmit={enviar} noValidate>
        <div className="form-grade">
          <Campo rotulo="Nome" nome="nome" value={form.nome} onChange={mudar} erro={c.nome} maxLength={100} autoComplete="off" />
          <Campo rotulo="E-mail" nome="email" type="email" value={form.email} onChange={mudar} erro={c.email} maxLength={150} autoComplete="off" />
          <Campo
            rotulo={edicao ? 'Nova senha (opcional)' : 'Senha'}
            nome="senha"
            type="password"
            value={form.senha}
            onChange={mudar}
            erro={c.senha}
            autoComplete="new-password"
            dica={edicao ? 'Deixe em branco para manter a senha atual.' : 'Mínimo de 6 caracteres.'}
          />
          {tipo === 'operadores' && (
            <Campo rotulo="Matrícula" nome="matricula" value={form.matricula} onChange={mudar} erro={c.matricula} maxLength={30} />
          )}
          {tipo === 'mecanicos' && (
            <>
              <Campo
                rotulo="Registro profissional"
                nome="registroProfissional"
                value={form.registroProfissional}
                onChange={mudar}
                erro={c.registroProfissional}
                maxLength={30}
              />
              <Campo
                rotulo="Especialidade (opcional)"
                nome="especialidade"
                value={form.especialidade}
                onChange={mudar}
                erro={c.especialidade}
                placeholder="Ex.: Motores diesel"
                maxLength={100}
              />
            </>
          )}
        </div>

        <label className="checkbox">
          <input type="checkbox" name="ativo" checked={form.ativo} onChange={mudar} disabled={souEu} />
          <span>
            Ativo
            <small>Usuários inativos não entram no app e não podem ser escolhidos em novas manutenções.</small>
          </span>
        </label>

        {erro && !Object.keys(c).length && <Erro erro={erro} />}

        <div className="form-rodape">
          {edicao && !souEu && (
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
