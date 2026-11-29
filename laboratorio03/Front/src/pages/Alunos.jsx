import { useEffect, useState } from 'react'
import { Plus, Trash2 } from 'lucide-react'
import api, { mensagemDeErro } from '../services/api'
import Modal from '../components/Modal'
import '../css/Tabela.css'
import '../css/Formulario.css'

const vazio = { nome: '', matricula: '', cursoId: '', login: '', senha: '' }

function Alunos() {
  const [alunos, setAlunos] = useState([])
  const [cursos, setCursos] = useState([])
  const [busca, setBusca] = useState('')
  const [form, setForm] = useState(null)
  const [erro, setErro] = useState('')
  const [erroForm, setErroForm] = useState('')

  async function carregar() {
    const [respAlunos, respCursos] = await Promise.all([api.get('/alunos'), api.get('/cursos')])
    setAlunos(respAlunos.data)
    setCursos(respCursos.data)
  }

  useEffect(() => {
    carregar().catch((error) => setErro(mensagemDeErro(error)))
  }, [])

  function nomeCurso(id) {
    const curso = cursos.find((c) => c.id === id)
    return curso ? curso.nome : '-'
  }

  function abrir() {
    setErroForm('')
    setForm(vazio)
  }

  async function salvar(e) {
    e.preventDefault()
    try {
      await api.post('/alunos', form)
      setForm(null)
      carregar()
    } catch (error) {
      setErroForm(mensagemDeErro(error))
    }
  }

  async function excluir(aluno) {
    if (!window.confirm(`Excluir o aluno ${aluno.nome}?`)) return
    setErro('')
    try {
      await api.delete(`/alunos/${aluno.id}`)
      carregar()
    } catch (error) {
      setErro(mensagemDeErro(error))
    }
  }

  const termo = busca.trim().toLowerCase()
  const filtrados = alunos.filter((a) => a.nome.toLowerCase().includes(termo) || a.matricula.includes(termo))

  return (
    <>
      <div className="pagina-topo">
        <div>
          <h1>Alunos</h1>
          <p>{alunos.length} alunos cadastrados.</p>
        </div>
        <button className="botao" onClick={abrir}>
          <Plus size={18} /> Novo aluno
        </button>
      </div>

      {erro && <p className="erro">{erro}</p>}

      <div className="filtros">
        <input placeholder="Buscar por nome ou matrícula" value={busca} onChange={(e) => setBusca(e.target.value)} />
      </div>

      <div className="tabela-caixa">
        <table className="tabela">
          <thead>
            <tr>
              <th>Matrícula</th>
              <th>Aluno</th>
              <th>Usuário</th>
              <th></th>
            </tr>
          </thead>
          <tbody>
            {filtrados.map((a) => (
              <tr key={a.id}>
                <td className="codigo">{a.matricula}</td>
                <td>
                  {a.nome}
                  <small>{nomeCurso(a.cursoId)}</small>
                </td>
                <td>{a.login}</td>
                <td className="acoes">
                  <button className="perigo" onClick={() => excluir(a)} title="Excluir">
                    <Trash2 size={16} />
                  </button>
                </td>
              </tr>
            ))}
            {filtrados.length === 0 && (
              <tr>
                <td colSpan={4} className="vazio">
                  Nenhum aluno encontrado.
                </td>
              </tr>
            )}
          </tbody>
        </table>
      </div>

      {form && (
        <Modal titulo="Novo aluno" onFechar={() => setForm(null)}>
          <form className="formulario" onSubmit={salvar}>
            <label>
              Nome
              <input value={form.nome} onChange={(e) => setForm({ ...form, nome: e.target.value })} required />
            </label>
            <div className="formulario-linha">
              <label>
                Matrícula
                <input
                  value={form.matricula}
                  onChange={(e) => setForm({ ...form, matricula: e.target.value })}
                  required
                />
              </label>
              <label>
                Curso
                <select value={form.cursoId} onChange={(e) => setForm({ ...form, cursoId: e.target.value })} required>
                  <option value="">Selecione</option>
                  {cursos.map((c) => (
                    <option key={c.id} value={c.id}>
                      {c.nome}
                    </option>
                  ))}
                </select>
              </label>
            </div>
            <div className="formulario-linha">
              <label>
                Usuário
                <input value={form.login} onChange={(e) => setForm({ ...form, login: e.target.value })} required />
              </label>
              <label>
                Senha
                <input
                  type="password"
                  minLength={4}
                  value={form.senha}
                  onChange={(e) => setForm({ ...form, senha: e.target.value })}
                  required
                />
              </label>
            </div>
            {erroForm && <p className="erro">{erroForm}</p>}
            <div className="formulario-botoes">
              <button type="button" className="botao botao-contorno" onClick={() => setForm(null)}>
                Cancelar
              </button>
              <button className="botao">Salvar</button>
            </div>
          </form>
        </Modal>
      )}
    </>
  )
}

export default Alunos
