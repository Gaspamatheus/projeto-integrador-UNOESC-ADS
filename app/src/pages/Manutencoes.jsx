import { Link, useSearchParams } from 'react-router-dom'
import { manutencoes } from '../api/recursos'
import { Carregando, Erro, Vazio } from '../components/Estado'
import Icone from '../components/Icone'
import ListaManutencoes from '../components/ListaManutencoes'
import useCarregar from '../components/useCarregar'
import useFila from '../components/useFila'
import { useAuth } from '../context/AuthContext'
import { dataHora } from '../util/formato'
import { porUrgencia } from './Inicio'

const FILTROS = [
  { valor: 'EM_ABERTO', rotulo: 'Em aberto', aceita: (m) => m.status === 'ABERTA' || m.status === 'EM_ANDAMENTO' },
  { valor: 'ABERTA', rotulo: 'Abertas', aceita: (m) => m.status === 'ABERTA' },
  { valor: 'EM_ANDAMENTO', rotulo: 'Em andamento', aceita: (m) => m.status === 'EM_ANDAMENTO' },
  { valor: 'CONCLUIDA', rotulo: 'Concluídas', aceita: (m) => m.status === 'CONCLUIDA' },
  { valor: 'CANCELADA', rotulo: 'Canceladas', aceita: (m) => m.status === 'CANCELADA' },
  { valor: 'TODAS', rotulo: 'Todas', aceita: () => true }
]

/**
 * Lista de manutenções com filtros. O gestor vê todas; o mecânico vê todas com as dele em destaque
 * (e pode mostrar só as dele); o operador vê as solicitações que ele mesmo abriu.
 */
export default function Manutencoes() {
  const { usuario, gestor, mecanico, operador } = useAuth()
  const [params, setParams] = useSearchParams()
  const { versao, pendentes } = useFila()
  const { dados, carregando, erro, recarregar } = useCarregar(() => manutencoes.listar(), [versao])

  const filtro = FILTROS.find((f) => f.valor === params.get('status')) || FILTROS[0]
  const somenteMinhas = mecanico && params.get('minhas') === '1'
  const busca = params.get('q') || ''

  function mudarParam(chave, valor) {
    const novos = new URLSearchParams(params)
    if (valor) novos.set(chave, valor)
    else novos.delete(chave)
    setParams(novos, { replace: true })
  }

  const termo = busca.trim().toLowerCase()
  const lista = (dados || [])
    .filter((m) => !operador || m.solicitanteId === usuario.id)
    .filter((m) => !somenteMinhas || m.mecanicoId === usuario.id)
    .filter(filtro.aceita)
    .filter(
      (m) =>
        !termo ||
        [m.id, m.equipamentoPatrimonio, m.equipamentoModelo, m.descricao, m.mecanicoNome]
          .join(' ')
          .toLowerCase()
          .includes(termo)
    )
    .sort(filtro.valor === 'EM_ABERTO' ? porUrgencia : () => 0)

  const naFila = pendentes.filter((i) => i.tipo === 'manutencao')

  return (
    <section>
      <div className="titulo-pagina">
        <h1>{operador ? 'Minhas solicitações' : 'Manutenções'}</h1>
        <Link to="/manutencoes/nova" className="btn btn-primario">
          <Icone nome="mais" tamanho={18} /> {gestor ? 'Nova manutenção' : 'Solicitar'}
        </Link>
      </div>

      <div className="filtros">
        <label className="busca">
          <Icone nome="busca" tamanho={18} />
          <input
            type="search"
            placeholder="Buscar por nº, patrimônio, descrição..."
            value={busca}
            onChange={(e) => mudarParam('q', e.target.value)}
            aria-label="Buscar manutenções"
          />
        </label>
        <div className="chips" role="group" aria-label="Filtrar por status">
          {mecanico && (
            <button
              className={`chip ${somenteMinhas ? 'chip-ativo' : ''}`}
              onClick={() => mudarParam('minhas', somenteMinhas ? '' : '1')}
              aria-pressed={somenteMinhas}
            >
              Só as minhas
            </button>
          )}
          {FILTROS.map((f) => (
            <button
              key={f.valor}
              className={`chip ${f === filtro ? 'chip-ativo' : ''}`}
              onClick={() => mudarParam('status', f.valor === 'EM_ABERTO' ? '' : f.valor)}
              aria-pressed={f === filtro}
            >
              {f.rotulo}
            </button>
          ))}
        </div>
      </div>

      {naFila.length > 0 && (
        <ul className="lista-cartoes lista-pendentes">
          {naFila.map((item) => (
            <li key={item.idCliente} className="cartao-item item-pendente">
              <div className="cartao-linha">
                <strong>{item.descricao}</strong>
                <span className="selo selo-pendente">Aguardando envio</span>
              </div>
              <small>Lançada em {dataHora(item.criadoEm)}, sem internet</small>
            </li>
          ))}
        </ul>
      )}

      {carregando && !dados ? (
        <Carregando />
      ) : erro && !dados ? (
        <Erro erro={erro} tentarDeNovo={recarregar} />
      ) : lista.length === 0 ? (
        <Vazio>Nenhuma manutenção encontrada com esses filtros.</Vazio>
      ) : (
        <>
          <p className="contagem">
            {lista.length} {lista.length === 1 ? 'manutenção' : 'manutenções'}
          </p>
          <ListaManutencoes lista={lista} meuId={mecanico ? usuario.id : undefined} />
        </>
      )}
    </section>
  )
}
