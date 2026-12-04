// Formatação no padrão brasileiro. A API envia datas como "AAAA-MM-DD"
// e data/hora como "AAAA-MM-DDTHH:mm:ss" (sem fuso: horário local do servidor).

const p2 = (n) => String(n).padStart(2, '0')

export function dataBR(iso) {
  if (!iso) return '—'
  const [a, m, d] = iso.slice(0, 10).split('-')
  return `${d}/${m}/${a}`
}

/** "2026-11-25T14:05:12" → "25/11/2026 14:05" */
export function dataHoraBR(iso) {
  if (!iso) return '—'
  const hora = iso.length > 10 ? ' ' + iso.slice(11, 16) : ''
  return dataBR(iso) + hora
}

/** Data e hora de um instante em milissegundos (itens da fila offline). */
export function dataHora(ms) {
  const d = new Date(ms)
  return `${p2(d.getDate())}/${p2(d.getMonth() + 1)}/${d.getFullYear()} ${p2(d.getHours())}:${p2(d.getMinutes())}`
}

export function hojeISO(d = new Date()) {
  return `${d.getFullYear()}-${p2(d.getMonth() + 1)}-${p2(d.getDate())}`
}

export function inicioDoMesISO(d = new Date()) {
  return `${d.getFullYear()}-${p2(d.getMonth() + 1)}-01`
}

/** Data de `dias` dias atrás (ex.: início padrão do relatório = últimos 30 dias). */
export function diasAtrasISO(dias, d = new Date()) {
  return hojeISO(new Date(d.getFullYear(), d.getMonth(), d.getDate() - dias))
}

/** Dias que faltam até a data (0 = hoje, negativo = atrasada). */
export function diasAte(iso, hoje = hojeISO()) {
  const utc = (s) => {
    const [a, m, d] = s.slice(0, 10).split('-').map(Number)
    return Date.UTC(a, m - 1, d)
  }
  return Math.round((utc(iso) - utc(hoje)) / 86400000)
}

export function numero(valor, casas = 0) {
  if (valor === null || valor === undefined || valor === '') return '—'
  return Number(valor).toLocaleString('pt-BR', { minimumFractionDigits: casas, maximumFractionDigits: casas })
}

export function moeda(valor) {
  if (valor === null || valor === undefined) return '—'
  return Number(valor).toLocaleString('pt-BR', { style: 'currency', currency: 'BRL' })
}

export function horas(valor) {
  return valor === null || valor === undefined ? '—' : `${numero(valor, 1)} h`
}

/** Quantidade sem casas decimais desnecessárias: 15 → "15", 1.5 → "1,5". */
export function quantidade(valor) {
  if (valor === null || valor === undefined) return '—'
  return Number(valor).toLocaleString('pt-BR', { maximumFractionDigits: 2 })
}

// Rótulos dos enums da API
export const STATUS_MANUTENCAO = {
  ABERTA: 'Aberta',
  EM_ANDAMENTO: 'Em andamento',
  CONCLUIDA: 'Concluída',
  CANCELADA: 'Cancelada'
}
export const PRIORIDADE = { BAIXA: 'Baixa', MEDIA: 'Média', ALTA: 'Alta', URGENTE: 'Urgente' }
export const TIPO_MANUTENCAO = { PREVENTIVA: 'Preventiva', CORRETIVA: 'Corretiva' }
export const STATUS_EQUIPAMENTO = { ATIVO: 'Ativo', EM_MANUTENCAO: 'Em manutenção', INATIVO: 'Inativo' }
export const PERFIL = { GESTOR: 'Gestor', OPERADOR: 'Operador', MECANICO: 'Mecânico' }
export const TIPO_ITEM = { PECA: 'Peça', SERVICO: 'Serviço' }

/** Ordem para listar da mais para a menos urgente. */
export const PESO_PRIORIDADE = { URGENTE: 0, ALTA: 1, MEDIA: 2, BAIXA: 3 }
