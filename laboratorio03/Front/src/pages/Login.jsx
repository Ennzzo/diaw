import { useState } from 'react'
import { Navigate, useNavigate } from 'react-router-dom'
import { useAuth } from '../context/AuthContext'
import { mensagemDeErro } from '../services/api'
import Selo from '../components/Selo'
import StatusIntegracao from '../components/StatusIntegracao'
import '../css/Login.css'

const usuariosTeste = [
  { login: 'secretaria', perfil: 'Secretaria' },
  { login: 'ana.lima', perfil: 'Professor' },
  { login: 'aluno2', perfil: 'Aluno' },
]

const etapas = [
  ['01', 'A secretaria gera o currículo do semestre'],
  ['02', 'Alunos escolhem 4 obrigatórias e 2 optativas'],
  ['03', 'Com 3 ou mais inscritos, a disciplina acontece'],
]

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
          <Selo tamanho={44} />
          <div>
            <strong>Sistema de Matrículas</strong>
            <span>Secretaria Acadêmica</span>
          </div>
        </div>

        <div className="login-chamada">
          <p className="login-semestre mono">Período letivo 2027/1</p>
          <h1>
            O semestre começa <em>na matrícula.</em>
          </h1>
          <ol className="login-etapas">
            {etapas.map(([numero, texto]) => (
              <li key={numero}>
                <span className="mono">{numero}</span>
                {texto}
              </li>
            ))}
          </ol>
        </div>

        <small>Laboratório 03 · DIAW · Engenharia de Software</small>
      </section>

      <section className="login-form">
        <form onSubmit={entrar}>
          <p className="login-ficha mono">Ficha de acesso</p>
          <h2>Entrar no sistema</h2>
          <p className="login-sub">Alunos, professores e secretaria usam o mesmo acesso.</p>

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

          <StatusIntegracao />

          <div className="login-teste">
            <strong>Usuários de teste · senha 1234</strong>
            <div className="login-teste-lista">
              {usuariosTeste.map((u) => (
                <button
                  type="button"
                  key={u.login}
                  onClick={() => setForm({ login: u.login, senha: '1234' })}
                >
                  <span className="mono">{u.login}</span>
                  <small>{u.perfil}</small>
                </button>
              ))}
            </div>
          </div>
        </form>
      </section>
    </div>
  )
}

export default Login
