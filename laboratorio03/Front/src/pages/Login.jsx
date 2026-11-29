import { useState } from 'react'
import { Navigate, useNavigate } from 'react-router-dom'
import { GraduationCap } from 'lucide-react'
import { useAuth } from '../context/AuthContext'
import { mensagemDeErro } from '../services/api'
import '../css/Login.css'

function Login() {
  const { usuario, login } = useAuth()
  const navigate = useNavigate()
  const [form, setForm] = useState({ login: '', senha: '' })
  const [erro, setErro] = useState('')
  const [carregando, setCarregando] = useState(false)

  if (usuario) {
    return <Navigate to="/" replace />
  }

  async function entrar(e) {
    e.preventDefault()
    setErro('')
    setCarregando(true)
    try {
      await login(form.login.trim(), form.senha)
      navigate('/')
    } catch (error) {
      setErro(mensagemDeErro(error))
    } finally {
      setCarregando(false)
    }
  }

  return (
    <div className="login">
      <section className="login-lado">
        <div className="login-marca">
          <GraduationCap size={30} strokeWidth={1.6} />
          <span>Sistema de Matrículas</span>
        </div>
        <div>
          <h1>Matrículas do semestre em um só lugar.</h1>
          <p>
            A secretaria monta o currículo, os alunos escolhem suas disciplinas e os professores
            acompanham quem está inscrito em cada turma.
          </p>
        </div>
        <small>Laboratório 03 · DIAW · PUC Minas</small>
      </section>

      <section className="login-form">
        <form onSubmit={entrar}>
          <h2>Entrar</h2>
          <p className="login-sub">Use o usuário e a senha fornecidos pela secretaria.</p>

          <label>
            Usuário
            <input
              value={form.login}
              onChange={(e) => setForm({ ...form, login: e.target.value })}
              autoComplete="username"
              required
            />
          </label>
          <label>
            Senha
            <input
              type="password"
              value={form.senha}
              onChange={(e) => setForm({ ...form, senha: e.target.value })}
              autoComplete="current-password"
              required
            />
          </label>
          {erro && <p className="erro">{erro}</p>}
          <button className="botao" disabled={carregando}>
            {carregando ? 'Entrando...' : 'Entrar'}
          </button>

          <div className="login-teste">
            <strong>Usuários de teste (senha 1234)</strong>
            <span>secretaria · ana.lima · aluno2</span>
          </div>
        </form>
      </section>
    </div>
  )
}

export default Login
