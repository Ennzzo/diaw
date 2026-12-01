import { useEffect, useState } from 'react'
import { verificarStatus } from '../services/statusService'

// de quanto em quanto tempo tenta de novo enquanto o back-end não responde
const INTERVALO_MS = 5000

/**
 * O back-end está no ar? E o MongoDB?
 * No Render (plano gratuito) a API "dorme" e pode levar até 1 minuto para acordar,
 * então enquanto algo não responder a verificação se repete a cada 5 segundos.
 */
export function useStatusIntegracao() {
  const [status, setStatus] = useState({ backend: 'verificando', mongodb: 'desconhecido' })

  useEffect(() => {
    let ativo = true
    let timer

    async function verificar() {
      const novo = await verificarStatus()
      if (!ativo) return
      setStatus(novo)
      if (novo.backend !== 'online' || novo.mongodb !== 'online') {
        timer = setTimeout(verificar, INTERVALO_MS)
      }
    }

    verificar()
    return () => {
      ativo = false
      clearTimeout(timer)
    }
  }, [])

  const conectado = status.backend === 'online' && status.mongodb === 'online'
  return { status, conectado }
}
