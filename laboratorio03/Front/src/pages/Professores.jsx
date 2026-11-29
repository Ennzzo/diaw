import { useEffect, useState } from 'react'
import { Plus, Trash2 } from 'lucide-react'
import api, { mensagemDeErro } from '../services/api'
import Modal from '../components/Modal'
import '../css/Tabela.css'
import '../css/Formulario.css'

const vazio = { nome: '', login: '', senha: '' }

function Professores() {
  const [professores, setProfessores] = useState([])
  const [form, setForm] = useState(null)
  const [erro, setErro] = useState('')
  const [erroForm, setErroForm] = useState('')

  async function carregar() {
    const { data } = await api.get('/professores')
    setProfessores(data)
  }

  useEffect(() => {
    carregar().catch((error) => setErro(mensagemDeErro(error)))
  }, [])

  function abrir() {
    setErroForm('')
    setForm(vazio)
  }

  async function salvar(e) {
    e.preventDefault()
    try {
      await api.post('/professores', form)
      setForm(null)
      carregar()
    } catch (error) {
      setErroForm(mensagemDeErro(error))
    }
  }

  async function excluir(professor) {
    if (!window.confirm(`Excluir o professor ${professor.nome}?`)) return
    setErro('')
    try {
      await api.delete(`/professores/${professor.id}`)
      carregar()
    } catch (error) {
      setErro(mensagemDeErro(error))
    }
  }

  return (
    <>
      <div className="pagina-topo">
        <div>
          <h1>Professores</h1>
          <p>Professores entram no sistema para ver os alunos matriculados nas suas turmas.</p>
        </div>
        <button className="botao" onClick={abrir}>
          <Plus size={18} /> Novo professor
        </button>
      </div>

      {erro && <p className="erro">{erro}</p>}

      <div className="tabela-caixa">
        <table className="tabela">
          <thead>
            <tr>
              <th>Nome</th>
              <th>Usuário</th>
              <th></th>
            </tr>
          </thead>
          <tbody>
            {professores.map((p) => (
              <tr key={p.id}>
                <td>{p.nome}</td>
                <td>{p.login}</td>
                <td className="acoes">
                  <button className="perigo" onClick={() => excluir(p)} title="Excluir">
                    <Trash2 size={16} />
                  </button>
                </td>
              </tr>
            ))}
            {professores.length === 0 && (
              <tr>
                <td colSpan={3} className="vazio">
                  Nenhum professor cadastrado.
                </td>
              </tr>
            )}
          </tbody>
        </table>
      </div>

      {form && (
        <Modal titulo="Novo professor" onFechar={() => setForm(null)}>
          <form className="formulario" onSubmit={salvar}>
            <label>
              Nome
              <input value={form.nome} onChange={(e) => setForm({ ...form, nome: e.target.value })} required />
            </label>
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

export default Professores
