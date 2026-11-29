import '../css/StatusBadge.css'

const textos = {
  EM_PREPARACAO: 'Em preparação',
  MATRICULAS_ABERTAS: 'Matrículas abertas',
  MATRICULAS_ENCERRADAS: 'Encerrado',
  ABERTA: 'Aberta',
  LOTADA: 'Lotada',
  ATIVA: 'Ativa',
  CANCELADA: 'Cancelada',
  OBRIGATORIA: 'Obrigatória',
  OPTATIVA: 'Optativa',
}

const cores = {
  EM_PREPARACAO: 'neutro',
  MATRICULAS_ABERTAS: 'sucesso',
  MATRICULAS_ENCERRADAS: 'neutro',
  ABERTA: 'sucesso',
  LOTADA: 'aviso',
  ATIVA: 'primaria',
  CANCELADA: 'perigo',
  OBRIGATORIA: 'primaria',
  OPTATIVA: 'neutro',
}

function StatusBadge({ status }) {
  return <span className={`status status-${cores[status]}`}>{textos[status]}</span>
}

export default StatusBadge
