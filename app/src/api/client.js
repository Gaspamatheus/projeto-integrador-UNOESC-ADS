// Cliente HTTP da API Spring Boot. Todas as rotas ficam sob /api (mesma origem do app).
// Transforma as respostas de erro da API ({ status, mensagem, campos: [{ campo, mensagem }] })
// em ApiError, com os erros de cada campo prontos para mostrar no formulário.

const BASE_URL = '/api'

export class ApiError extends Error {
  constructor(status, mensagem, campos = {}) {
    super(mensagem)
    this.name = 'ApiError'
    this.status = status
    this.campos = campos
  }

  /** true quando a requisição nem chegou na API (sem internet ou API fora do ar). */
  get semConexao() {
    return this.status === 0
  }
}

/** [{ campo: 'nome', mensagem: 'O nome é obrigatório' }] → { nome: 'O nome é obrigatório' } */
export function camposPorNome(lista) {
  if (!Array.isArray(lista)) return {}
  return lista.reduce((acc, { campo, mensagem }) => {
    if (campo && !acc[campo]) acc[campo] = mensagem
    return acc
  }, {})
}

export async function request(caminho, { method = 'GET', body, params } = {}) {
  let url = BASE_URL + caminho
  if (params) {
    const qs = new URLSearchParams()
    Object.entries(params).forEach(([k, v]) => {
      if (v !== undefined && v !== null && v !== '') qs.append(k, v)
    })
    const texto = qs.toString()
    if (texto) url += '?' + texto
  }

  const headers = { Accept: 'application/json' }
  if (body !== undefined) headers['Content-Type'] = 'application/json'

  let resposta
  try {
    resposta = await fetch(url, {
      method,
      headers,
      body: body !== undefined ? JSON.stringify(body) : undefined
    })
  } catch {
    throw new ApiError(0, 'Sem conexão com o servidor. Verifique a internet ou se a API está rodando.')
  }

  if (resposta.status === 204) return null

  const tipo = resposta.headers.get('content-type') || ''
  const dados = tipo.includes('json') ? await resposta.json().catch(() => null) : null

  if (!resposta.ok) {
    const mensagem = dados?.mensagem || mensagemPadrao(resposta.status)
    throw new ApiError(resposta.status, mensagem, camposPorNome(dados?.campos))
  }
  return dados
}

function mensagemPadrao(status) {
  if (status === 404) return 'Registro não encontrado.'
  if (status >= 500) return 'Erro no servidor. Tente de novo em instantes.'
  return 'Não foi possível concluir a operação.'
}

export const api = {
  get: (caminho, params) => request(caminho, { params }),
  post: (caminho, body) => request(caminho, { method: 'POST', body }),
  put: (caminho, body) => request(caminho, { method: 'PUT', body }),
  patch: (caminho, body) => request(caminho, { method: 'PATCH', body }),
  del: (caminho) => request(caminho, { method: 'DELETE' })
}
