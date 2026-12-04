import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest'
import { abrirBanco, FILA } from './db'
import { descartar, enviarOuEnfileirar, listarFila, ouvirFila, pendentes, sincronizar, tentarDeNovo } from './fila'

const json = (status, corpo) =>
  Promise.resolve(new Response(JSON.stringify(corpo), { status, headers: { 'Content-Type': 'application/json' } }))
const semRede = () => Promise.reject(new TypeError('Failed to fetch'))

function ficarOffline(offline) {
  Object.defineProperty(navigator, 'onLine', { configurable: true, get: () => !offline })
}

const lancamento = (equipamentoId, horas) => [
  '/registros-horas',
  { equipamentoId, operadorId: 2, data: '2026-11-20', horas },
  { tipo: 'horas', descricao: `PAT-000${equipamentoId}: ${horas} h` }
]
const esperar = () => new Promise((r) => setTimeout(r, 2))

describe('fila offline', () => {
  beforeEach(async () => {
    await (await abrirBanco()).clear(FILA)
    vi.stubGlobal('fetch', vi.fn())
    ficarOffline(false)
  })
  afterEach(() => vi.unstubAllGlobals())

  it('com internet envia direto, com um idCliente, e não guarda nada', async () => {
    fetch.mockReturnValue(json(201, { id: 10 }))

    const r = await enviarOuEnfileirar(...lancamento(1, 8))

    expect(r).toEqual({ enfileirado: false, dados: { id: 10 } })
    expect(await pendentes()).toBe(0)
    const corpo = JSON.parse(fetch.mock.calls[0][1].body)
    expect(corpo.idCliente).toMatch(/^[0-9a-f-]{36}$/)
  })

  it('sem internet guarda no IndexedDB sem chamar a API', async () => {
    ficarOffline(true)

    const r = await enviarOuEnfileirar(...lancamento(1, 8))

    expect(r.enfileirado).toBe(true)
    expect(fetch).not.toHaveBeenCalled()
    const [item] = await listarFila()
    expect(item).toMatchObject({ tipo: 'horas', caminho: '/registros-horas', descricao: 'PAT-0001: 8 h', erro: null })
    expect(item.corpo.horas).toBe(8)
  })

  it('guarda na fila quando a rede cai no meio do envio', async () => {
    fetch.mockImplementation(semRede)
    const r = await enviarOuEnfileirar(...lancamento(1, 8))
    expect(r.enfileirado).toBe(true)
    expect(await pendentes()).toBe(1)
  })

  it('erro de validação ou de regra não vai para a fila: o formulário mostra na hora', async () => {
    fetch.mockReturnValue(json(409, { mensagem: 'O equipamento PAT-0001 está inativo' }))
    await expect(enviarOuEnfileirar(...lancamento(1, 8))).rejects.toThrow('está inativo')
    expect(await pendentes()).toBe(0)
  })

  it('quando a rede volta, reenvia na ordem e mantém o mesmo idCliente', async () => {
    ficarOffline(true)
    const a = await enviarOuEnfileirar(...lancamento(1, 8))
    await esperar()
    const b = await enviarOuEnfileirar(...lancamento(2, 5))

    ficarOffline(false)
    fetch.mockImplementation(() => json(201, {}))
    const r = await sincronizar()

    expect(r).toEqual({ enviados: 2, falhas: 0, restantes: 0 })
    const enviados = fetch.mock.calls.map(([, op]) => JSON.parse(op.body).idCliente)
    expect(enviados).toEqual([a.item.idCliente, b.item.idCliente])
    expect(await listarFila()).toHaveLength(0)
  })

  it('para no primeiro erro de conexão e deixa o resto para depois', async () => {
    ficarOffline(true)
    await enviarOuEnfileirar(...lancamento(1, 8))
    await esperar()
    await enviarOuEnfileirar(...lancamento(2, 5))
    ficarOffline(false)
    fetch.mockReturnValueOnce(json(201, {})).mockImplementationOnce(semRede)

    const r = await sincronizar()

    expect(r).toEqual({ enviados: 1, falhas: 0, restantes: 1 })
    const [restante] = await listarFila()
    expect(restante.corpo.equipamentoId).toBe(2)
    expect(restante.tentativas).toBe(1)
  })

  it('item recusado pela API vira falha e não trava os outros', async () => {
    ficarOffline(true)
    await enviarOuEnfileirar(...lancamento(1, 8))
    await esperar()
    await enviarOuEnfileirar(...lancamento(2, 5))
    ficarOffline(false)
    fetch
      .mockReturnValueOnce(json(409, { mensagem: 'O equipamento PAT-0001 está inativo' }))
      .mockReturnValueOnce(json(201, {}))

    const r = await sincronizar()

    expect(r).toEqual({ enviados: 1, falhas: 1, restantes: 0 })
    const [falha] = await listarFila()
    expect(falha.erro).toEqual({ status: 409, mensagem: 'O equipamento PAT-0001 está inativo' })
    expect(await pendentes()).toBe(0)

    // depois de resolver no servidor (reativar o equipamento), dá para tentar de novo
    fetch.mockReturnValueOnce(json(201, {}))
    await tentarDeNovo(falha.idCliente)
    expect(await listarFila()).toHaveLength(0)
  })

  it('avisa a interface quando a fila muda e permite descartar', async () => {
    const ouvinte = vi.fn()
    const parar = ouvirFila(ouvinte)
    ficarOffline(true)
    const { item } = await enviarOuEnfileirar(...lancamento(1, 8))
    await descartar(item.idCliente)
    parar()

    expect(ouvinte).toHaveBeenCalledTimes(2)
    expect(await listarFila()).toHaveLength(0)
  })
})
