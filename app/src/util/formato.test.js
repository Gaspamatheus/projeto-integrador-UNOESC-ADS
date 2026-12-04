import { describe, expect, it } from 'vitest'
import { dataBR, dataHoraBR, diasAte, diasAtrasISO, hojeISO, horas, inicioDoMesISO, moeda, quantidade } from './formato'

describe('formatação', () => {
  it('datas no padrão brasileiro', () => {
    expect(dataBR('2026-11-25')).toBe('25/11/2026')
    expect(dataBR('2026-11-25T14:05:12')).toBe('25/11/2026')
    expect(dataBR(null)).toBe('—')
    expect(dataHoraBR('2026-11-25T14:05:12.123')).toBe('25/11/2026 14:05')
    expect(dataHoraBR(undefined)).toBe('—')
  })

  it('hoje e início do mês usam a data local', () => {
    const d = new Date(2026, 0, 9, 23, 30)
    expect(hojeISO(d)).toBe('2026-01-09')
    expect(inicioDoMesISO(d)).toBe('2026-01-01')
    expect(diasAtrasISO(30, d)).toBe('2025-12-10')
  })

  it('dias até a data prevista (negativo = atrasada)', () => {
    expect(diasAte('2026-12-05', '2026-12-03')).toBe(2)
    expect(diasAte('2026-12-03', '2026-12-03')).toBe(0)
    expect(diasAte('2026-11-30', '2026-12-03')).toBe(-3)
  })

  it('números, moeda e horas', () => {
    // o Intl usa espaço não separável entre R$ e o valor
    expect(moeda(1073.4).replace(/\s/g, ' ')).toBe('R$ 1.073,40')
    expect(moeda(null)).toBe('—')
    expect(horas(1250)).toBe('1.250,0 h')
    expect(quantidade(15)).toBe('15')
    expect(quantidade(1.5)).toBe('1,5')
  })
})
