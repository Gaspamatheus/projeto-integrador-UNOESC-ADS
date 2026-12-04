import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest'
import { api, ApiError, camposPorNome } from './client'

const json = (status, corpo) =>
  Promise.resolve(new Response(JSON.stringify(corpo), { status, headers: { 'Content-Type': 'application/json' } }))

describe('cliente da API', () => {
  beforeEach(() => vi.stubGlobal('fetch', vi.fn()))
  afterEach(() => vi.unstubAllGlobals())

  it('chama /api com os filtros na query string, ignorando os vazios', async () => {
    fetch.mockReturnValue(json(200, []))

    await api.get('/manutencoes', { status: 'ABERTA', equipamentoId: null, mecanicoId: '' })

    expect(fetch.mock.calls[0][0]).toBe('/api/manutencoes?status=ABERTA')
  })

  it('envia JSON no corpo e devolve a resposta', async () => {
    fetch.mockReturnValue(json(201, { id: 7 }))

    const r = await api.post('/equipamentos', { patrimonio: 'PAT-9' })

    const [, opcoes] = fetch.mock.calls[0]
    expect(opcoes.method).toBe('POST')
    expect(opcoes.headers['Content-Type']).toBe('application/json')
    expect(JSON.parse(opcoes.body)).toEqual({ patrimonio: 'PAT-9' })
    expect(r).toEqual({ id: 7 })
  })

  it('204 (exclusão) devolve null', async () => {
    fetch.mockReturnValue(Promise.resolve(new Response(null, { status: 204 })))
    expect(await api.del('/pecas/1')).toBeNull()
  })

  it('erro de validação vira ApiError com a mensagem de cada campo', async () => {
    fetch.mockReturnValue(
      json(400, {
        status: 400,
        mensagem: 'Dados inválidos na requisição',
        campos: [
          { campo: 'patrimonio', mensagem: 'O patrimônio é obrigatório' },
          { campo: 'ano', mensagem: 'O ano é obrigatório' }
        ]
      })
    )

    const erro = await api.post('/equipamentos', {}).catch((e) => e)

    expect(erro).toBeInstanceOf(ApiError)
    expect(erro.status).toBe(400)
    expect(erro.message).toBe('Dados inválidos na requisição')
    expect(erro.campos).toEqual({ patrimonio: 'O patrimônio é obrigatório', ano: 'O ano é obrigatório' })
  })

  it('regra de negócio (409) traz a mensagem da API', async () => {
    fetch.mockReturnValue(json(409, { mensagem: 'Estoque insuficiente' }))
    await expect(api.post('/manutencoes/1/itens', {})).rejects.toThrow('Estoque insuficiente')
  })

  it('sem rede vira ApiError com semConexao = true', async () => {
    fetch.mockRejectedValue(new TypeError('Failed to fetch'))

    const erro = await api.get('/pecas').catch((e) => e)

    expect(erro.semConexao).toBe(true)
    expect(erro.status).toBe(0)
  })

  it('camposPorNome ignora entradas inválidas e mantém a primeira mensagem do campo', () => {
    expect(camposPorNome(undefined)).toEqual({})
    expect(
      camposPorNome([
        { campo: 'senha', mensagem: 'primeira' },
        { campo: 'senha', mensagem: 'segunda' }
      ])
    ).toEqual({ senha: 'primeira' })
  })
})
