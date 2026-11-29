export function formatarData(data) {
  return new Date(data).toLocaleDateString('pt-BR')
}

export function formatarMoeda(valor) {
  return valor.toLocaleString('pt-BR', { style: 'currency', currency: 'BRL' })
}
