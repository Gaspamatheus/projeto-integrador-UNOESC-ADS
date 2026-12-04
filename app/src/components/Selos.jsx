// Etiquetas coloridas dos status e prioridades (as cores estão em estilos.css).
import { PRIORIDADE, STATUS_EQUIPAMENTO, STATUS_MANUTENCAO, TIPO_MANUTENCAO } from '../util/formato'

const classe = (valor) => String(valor).toLowerCase().replace('_', '-')

export function SeloStatus({ status }) {
  return <span className={`selo selo-${classe(status)}`}>{STATUS_MANUTENCAO[status] || status}</span>
}

export function SeloPrioridade({ prioridade }) {
  return <span className={`selo selo-prio-${classe(prioridade)}`}>{PRIORIDADE[prioridade] || prioridade}</span>
}

export function SeloTipo({ tipo }) {
  return <span className="selo selo-tipo">{TIPO_MANUTENCAO[tipo] || tipo}</span>
}

export function SeloEquipamento({ status }) {
  return <span className={`selo selo-eq-${classe(status)}`}>{STATUS_EQUIPAMENTO[status] || status}</span>
}

export function SeloAtivo({ ativo }) {
  return <span className={`selo ${ativo ? 'selo-eq-ativo' : 'selo-eq-inativo'}`}>{ativo ? 'Ativo' : 'Inativo'}</span>
}
