import { StrictMode } from 'react'
import { createRoot } from 'react-dom/client'
import './index.css'
import App from './App.jsx'

// usa o tema salvo ou, na primeira visita, o do sistema operacional
const temaSalvo = localStorage.getItem('tema')
const sistemaEscuro = window.matchMedia('(prefers-color-scheme: dark)').matches
document.documentElement.dataset.tema = temaSalvo || (sistemaEscuro ? 'escuro' : 'claro')

createRoot(document.getElementById('root')).render(
  <StrictMode>
    <App />
  </StrictMode>,
)
