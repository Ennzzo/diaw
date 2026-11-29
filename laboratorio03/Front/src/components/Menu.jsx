import { NavLink, useNavigate } from 'react-router-dom'
import { GraduationCap, LogOut } from 'lucide-react'
import { useAuth } from '../context/AuthContext'
import menuPorPerfil from './menuPorPerfil'
import BotaoTema from './BotaoTema'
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
        <GraduationCap size={24} strokeWidth={1.6} />
        <span>Matrículas</span>
      </div>

      <div className="menu-usuario">
        <strong>{usuario.nome}</strong>
        <span>
          {nomesPerfil[usuario.perfil]}
          {usuario.matricula && ` · ${usuario.matricula}`}
        </span>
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
