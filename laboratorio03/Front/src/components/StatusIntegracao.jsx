import { useStatusIntegracao } from '../hooks/useStatusIntegracao'
import '../css/StatusIntegracao.css'

function rotulo({ backend, mongodb }) {
  if (backend === 'verificando') return 'Conectando ao servidor…'
  if (backend === 'offline') return 'Acordando o servidor (até 1 min)…'
  if (mongodb !== 'online') return 'Servidor no ar, banco sem resposta'
  return 'Servidor e banco conectados'
}

// indicador discreto da corrente React → Spring Boot → MongoDB Atlas
function StatusIntegracao({ claro = false }) {
  const { status, conectado } = useStatusIntegracao()
  const estado = conectado ? 'online' : status.backend === 'online' ? 'parcial' : 'aguardando'

  return (
    <p
      className={`status-integracao status-integracao-${estado}${claro ? ' status-integracao-claro' : ''}`}
      role="status"
      title="React + Vite → Spring Boot → MongoDB Atlas"
    >
      <span className="status-integracao-ponto" aria-hidden="true"></span>
      {rotulo(status)}
    </p>
  )
}

export default StatusIntegracao
