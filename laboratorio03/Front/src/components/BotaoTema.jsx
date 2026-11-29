import { useState } from 'react'
import { Moon, Sun } from 'lucide-react'

function BotaoTema() {
  const [tema, setTema] = useState(document.documentElement.dataset.tema)

  function alternar() {
    const novo = tema === 'escuro' ? 'claro' : 'escuro'
    document.documentElement.dataset.tema = novo
    localStorage.setItem('tema', novo)
    setTema(novo)
  }

  return (
    <button onClick={alternar} title={tema === 'escuro' ? 'Usar tema claro' : 'Usar tema escuro'}>
      {tema === 'escuro' ? <Sun size={18} strokeWidth={1.8} /> : <Moon size={18} strokeWidth={1.8} />}
      <span>{tema === 'escuro' ? 'Tema claro' : 'Tema escuro'}</span>
    </button>
  )
}

export default BotaoTema
