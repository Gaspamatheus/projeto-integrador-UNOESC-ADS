import { useEffect } from 'react'
import { Link, NavLink, Outlet } from 'react-router-dom'
import { useAuth } from '../context/AuthContext'
import { iniciarSincronizacaoAutomatica } from '../offline/fila'
import { PERFIL } from '../util/formato'
import { menuDo } from './menus'
import useOnline from './useOnline'
import useFila from './useFila'
import useNaoLidas from './useNaoLidas'
import Icone from './Icone'
import InstalarApp from './InstalarApp'
import AtualizacaoApp from './AtualizacaoApp'

/**
 * Estrutura comum das telas. Mobile first: no celular o menu fica embaixo (fácil de alcançar
 * com o polegar); a partir de 900px vira uma barra lateral com todos os itens.
 */
export default function Layout() {
  const { usuario, sair } = useAuth()
  const online = useOnline()
  const { pendentes, falhas, sincronizando, enviarAgora } = useFila()
  const naoLidas = useNaoLidas(usuario?.id)
  const menu = menuDo(usuario?.perfil)
  const temExtras = menu.some((item) => item.extra)
  const totalFila = pendentes.length + falhas.length

  // reenvia a fila offline sozinho enquanto o usuário estiver no app
  useEffect(() => iniciarSincronizacaoAutomatica(), [])

  return (
    <div className="casca">
      <header className="topo">
        <Link to="/" className="marca">
          <img src="/icone.svg" alt="" width="30" height="30" />
          <span>Manutenção</span>
        </Link>
        <div className="topo-usuario">
          <span className="topo-nome">
            {usuario?.nome}
            <small>{PERFIL[usuario?.perfil]}</small>
          </span>
          <button className="btn-icone" onClick={sair} title="Sair" aria-label="Sair">
            <Icone nome="sair" />
          </button>
        </div>
      </header>

      <div className="faixas">
        {!online && (
          <div className="faixa faixa-offline" role="status">
            <Icone nome="nuvem" tamanho={18} />
            <span className="faixa-texto">
              Sem internet. Você vê os últimos dados salvos e pode lançar horas e solicitar manutenções: eles são
              enviados quando a conexão voltar.
            </span>
          </div>
        )}
        {pendentes.length > 0 && (
          <div className="faixa faixa-pendente" role="status">
            <Icone nome="relogio" tamanho={18} />
            <span className="faixa-texto">
              {pendentes.length === 1 ? '1 lançamento aguardando envio' : `${pendentes.length} lançamentos aguardando envio`}
            </span>
            {online && (
              <button className="btn btn-pequeno" onClick={enviarAgora} disabled={sincronizando}>
                {sincronizando ? 'Enviando...' : 'Enviar agora'}
              </button>
            )}
            <Link to="/pendencias" className="faixa-link">
              Ver
            </Link>
          </div>
        )}
        {falhas.length > 0 && (
          <div className="faixa faixa-falha" role="alert">
            <Icone nome="alerta" tamanho={18} />
            <span className="faixa-texto">
              {falhas.length === 1 ? '1 lançamento não foi aceito' : `${falhas.length} lançamentos não foram aceitos`}{' '}
              pelo servidor.
            </span>
            <Link to="/pendencias" className="faixa-link">
              Resolver
            </Link>
          </div>
        )}
        <AtualizacaoApp />
        <InstalarApp />
      </div>

      <nav className="menu" aria-label="Menu principal">
        {menu.map((item) => (
          <NavLink key={item.para} to={item.para} end={item.fim} className={`menu-item ${item.extra ? 'menu-extra' : ''}`}>
            <span className="menu-icone-contador">
              <Icone nome={item.icone} />
              {item.notificacoes && naoLidas > 0 && (
                <span className="contador" aria-label={`${naoLidas} não lidas`}>
                  {naoLidas}
                </span>
              )}
            </span>
            <span className="menu-rotulo-curto">{item.curto || item.rotulo}</span>
            <span className="menu-rotulo">{item.rotulo}</span>
          </NavLink>
        ))}
        {totalFila > 0 && (
          <NavLink to="/pendencias" className="menu-item">
            <span className="menu-icone-contador">
              <Icone nome="enviar" />
              <span className="contador">{totalFila}</span>
            </span>
            <span className="menu-rotulo-curto">Enviar</span>
            <span className="menu-rotulo">Pendências</span>
          </NavLink>
        )}
        {temExtras && (
          <NavLink to="/mais" className="menu-item menu-mais">
            <Icone nome="menu" />
            <span>Mais</span>
          </NavLink>
        )}
        <a className="menu-rodape" href="/swagger-ui.html" target="_blank" rel="noreferrer">
          <Icone nome="documento" tamanho={16} /> Documentação da API
        </a>
      </nav>

      <main className="conteudo">
        <Outlet />
      </main>
    </div>
  )
}
