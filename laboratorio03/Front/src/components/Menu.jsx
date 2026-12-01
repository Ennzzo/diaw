import { NavLink, useNavigate } from 'react-router-dom'
import { LogOut } from 'lucide-react'
import { useAuth } from '../context/AuthContext'
import menuPorPerfil from './menuPorPerfil'
import BotaoTema from './BotaoTema'
import Selo from './Selo'
import StatusIntegracao from './StatusIntegracao'
import '../css/Menu.css'

const nomesPerfil = {
  SECRETARIA: 'Secretaria',
  PROFESSOR: 'Professor',
  ALUNO: 'Aluno',
}

function Menu() {
  const { usuario, logout } = useAuth()
  const navigate = useNavigate()

  function sair() {
    logout()
    navigate('/login')
  }

  return (
    <aside className="menu">
      <div className="menu-marca">
        <Selo tamanho={38} />
        <div>
          <strong>Matrículas</strong>
          <span>Secretaria Acadêmica</span>
        </div>
      </div>

      <div className="menu-usuario">
        <span className="menu-usuario-perfil">{nomesPerfil[usuario.perfil]}</span>
        <strong>{usuario.nome}</strong>
        {usuario.matricula && <span className="menu-usuario-matricula mono">Nº {usuario.matricula}</span>}
      </div>

      <nav className="menu-links">
        {menuPorPerfil[usuario.perfil].map(({ para, texto, icone: Icone }) => (
          <NavLink key={para} to={para}>
            <Icone size={18} strokeWidth={1.8} />
            {texto}
          </NavLink>
        ))}
      </nav>

      <div className="menu-rodape">
        <StatusIntegracao claro />
        <BotaoTema />
        <button onClick={sair}>
          <LogOut size={18} strokeWidth={1.8} />
          <span>Sair</span>
        </button>
      </div>
    </aside>
  )
}

export default Menu
