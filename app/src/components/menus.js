// Menu de cada perfil. No celular cabem 5 itens na barra de baixo: os marcados com `extra`
// ficam na tela "Mais"; no computador (menu lateral) todos aparecem.
// `curto` é o rótulo usado na barra de baixo do celular, onde cada item tem só ~75px.
const INICIO = { para: '/', rotulo: 'Início', icone: 'casa', fim: true }
const EQUIPAMENTOS = { para: '/equipamentos', rotulo: 'Equipamentos', curto: 'Máquinas', icone: 'trator' }
const NOTIFICACOES = { para: '/notificacoes', rotulo: 'Avisos', icone: 'sino', notificacoes: true }

export const MENUS = {
  GESTOR: [
    INICIO,
    { para: '/manutencoes', rotulo: 'Manutenções', icone: 'chave' },
    EQUIPAMENTOS,
    { para: '/pecas', rotulo: 'Peças', icone: 'caixa', extra: true },
    { para: '/horas', rotulo: 'Horas', icone: 'relogio', extra: true },
    { para: '/pessoas', rotulo: 'Pessoas', icone: 'pessoas', extra: true },
    { para: '/relatorio', rotulo: 'Relatório', icone: 'grafico', extra: true },
    NOTIFICACOES
  ],
  MECANICO: [
    INICIO,
    { para: '/manutencoes', rotulo: 'Manutenções', icone: 'chave' },
    EQUIPAMENTOS,
    { para: '/pecas', rotulo: 'Peças', icone: 'caixa' },
    NOTIFICACOES
  ],
  OPERADOR: [
    INICIO,
    { para: '/manutencoes', rotulo: 'Solicitações', curto: 'Pedidos', icone: 'chave' },
    { para: '/horas', rotulo: 'Horas', icone: 'relogio' },
    EQUIPAMENTOS,
    NOTIFICACOES
  ]
}

export function menuDo(perfil) {
  return MENUS[perfil] || []
}
