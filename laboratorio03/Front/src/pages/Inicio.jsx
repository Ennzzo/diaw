import { useAuth } from '../context/AuthContext'

function Inicio() {
  const { usuario, logout } = useAuth()

  return (
    <main style={{ padding: 32 }}>
      <h1>Olá, {usuario.nome}</h1>
      <button className="botao" onClick={logout}>
        Sair
      </button>
    </main>
  )
}

export default Inicio
