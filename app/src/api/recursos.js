// Uma função para cada endpoint da API usado pelo app (a lista completa está no Swagger).
import { api } from './client'

export const auth = {
  login: (email, senha) => api.post('/auth/login', { email, senha })
}

export const equipamentos = {
  listar: (status) => api.get('/equipamentos', { status }),
  buscar: (id) => api.get(`/equipamentos/${id}`),
  criar: (dados) => api.post('/equipamentos', dados),
  atualizar: (id, dados) => api.put(`/equipamentos/${id}`, dados),
  alterarStatus: (id, status) => api.patch(`/equipamentos/${id}/status`, { status }),
  excluir: (id) => api.del(`/equipamentos/${id}`)
}

export const pecas = {
  listar: () => api.get('/pecas'),
  estoqueBaixo: () => api.get('/pecas/estoque-baixo'),
  buscar: (id) => api.get(`/pecas/${id}`),
  criar: (dados) => api.post('/pecas', dados),
  atualizar: (id, dados) => api.put(`/pecas/${id}`, dados),
  excluir: (id) => api.del(`/pecas/${id}`)
}

export const manutencoes = {
  /** filtros: { status, equipamentoId, mecanicoId } */
  listar: (filtros) => api.get('/manutencoes', filtros),
  buscar: (id) => api.get(`/manutencoes/${id}`),
  // a abertura passa pela fila offline (offline/fila.js); este caminho é usado por ela
  caminhoAbrir: '/manutencoes',
  atualizar: (id, dados) => api.put(`/manutencoes/${id}`, dados),
  alterarStatus: (id, status) => api.patch(`/manutencoes/${id}/status`, { status }),
  excluir: (id) => api.del(`/manutencoes/${id}`)
}

export const itens = {
  adicionar: (manutencaoId, dados) => api.post(`/manutencoes/${manutencaoId}/itens`, dados),
  remover: (manutencaoId, itemId) => api.del(`/manutencoes/${manutencaoId}/itens/${itemId}`)
}

export const horas = {
  /** filtros: { equipamentoId, operadorId } */
  listar: (filtros) => api.get('/registros-horas', filtros),
  // o lançamento passa pela fila offline (offline/fila.js); este caminho é usado por ela
  caminhoLancar: '/registros-horas',
  excluir: (id) => api.del(`/registros-horas/${id}`)
}

/** Cadastro de pessoas: cada perfil tem seu endpoint. */
export const TIPOS_PESSOA = {
  gestores: { perfil: 'GESTOR', singular: 'Gestor', plural: 'Gestores' },
  operadores: { perfil: 'OPERADOR', singular: 'Operador', plural: 'Operadores' },
  mecanicos: { perfil: 'MECANICO', singular: 'Mecânico', plural: 'Mecânicos' }
}

export const pessoas = {
  listar: (tipo) => api.get(`/${tipo}`),
  buscar: (tipo, id) => api.get(`/${tipo}/${id}`),
  criar: (tipo, dados) => api.post(`/${tipo}`, dados),
  atualizar: (tipo, id, dados) => api.put(`/${tipo}/${id}`, dados),
  excluir: (tipo, id) => api.del(`/${tipo}/${id}`)
}

export const notificacoes = {
  listar: (usuarioId, lida) => api.get('/notificacoes', { usuarioId, lida }),
  marcarComoLida: (id) => api.patch(`/notificacoes/${id}/lida`),
  excluir: (id) => api.del(`/notificacoes/${id}`)
}

export const relatorios = {
  manutencoes: (inicio, fim) => api.get('/relatorios/manutencoes', { inicio, fim })
}
