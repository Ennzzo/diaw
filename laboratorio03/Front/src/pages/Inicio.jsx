import { Navigate } from 'react-router-dom'
import { useAuth } from '../context/AuthContext'
import menuPorPerfil from '../components/menuPorPerfil'

// cada perfil comeca na primeira tela do seu menu
function Inicio() {
  const { usuario } = useAuth()
  return <Navigate to={menuPorPerfil[usuario.perfil][0].para} replace />
}

export default Inicio
