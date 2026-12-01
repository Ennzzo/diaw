import api from './api'

/**
 * Pergunta ao back-end se ele está no ar e se consegue falar com o MongoDB Atlas.
 * Nunca lança erro: sempre devolve o estado de cada parte.
 */
export async function verificarStatus() {
  try {
    const { data } = await api.get('/status', { timeout: 15000 })
    return {
      backend: 'online',
      mongodb: data?.banco === 'online' ? 'online' : 'offline',
    }
  } catch {
    // sem resposta do back-end não dá para saber nada do banco
    return { backend: 'offline', mongodb: 'desconhecido' }
  }
}
