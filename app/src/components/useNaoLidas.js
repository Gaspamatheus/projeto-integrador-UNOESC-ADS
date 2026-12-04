import { useCallback, useEffect, useState } from 'react'
import { notificacoes } from '../api/recursos'

const EVENTO = 'notificacoes-mudaram'
const UM_MINUTO = 60 * 1000

/** As telas chamam isto depois de marcar/excluir notificações, para o contador do menu atualizar. */
export function avisarNotificacoesMudaram() {
  window.dispatchEvent(new Event(EVENTO))
}

/**
 * Quantidade de notificações não lidas do usuário (contador do menu).
 * Atualiza a cada minuto, quando o app volta para a tela e quando outra tela avisa que mudou.
 */
export default function useNaoLidas(usuarioId) {
  const [quantidade, setQuantidade] = useState(0)

  const atualizar = useCallback(() => {
    if (!usuarioId) return
    notificacoes
      .listar(usuarioId, false)
      .then((lista) => setQuantidade(lista.length))
      .catch(() => {}) // sem internet: mantém o último valor
  }, [usuarioId])

  useEffect(() => {
    atualizar()
    const aoVoltar = () => document.visibilityState === 'visible' && atualizar()
    window.addEventListener(EVENTO, atualizar)
    document.addEventListener('visibilitychange', aoVoltar)
    const timer = setInterval(atualizar, UM_MINUTO)
    return () => {
      window.removeEventListener(EVENTO, atualizar)
      document.removeEventListener('visibilitychange', aoVoltar)
      clearInterval(timer)
    }
  }, [atualizar])

  return quantidade
}
