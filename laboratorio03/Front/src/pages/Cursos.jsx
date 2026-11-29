import { useEffect, useState } from 'react'
import { Pencil, Plus, Trash2 } from 'lucide-react'
import api, { mensagemDeErro } from '../services/api'
import Modal from '../components/Modal'
import '../css/Tabela.css'
import '../css/Formulario.css'

const vazio = { nome: '', creditos: '' }

function Cursos() {
  const [cursos, setCursos] = useState([])
  const [disciplinas, setDisciplinas] = useState([])
  const [form, setForm] = useState(null)
  const [erro, setErro] = useState('')
  const [erroForm, setErroForm] = useState('')

  async function carregar() {
    const [respCursos, respDisciplinas] = await Promise.all([api.get('/cursos'), api.get('/disciplinas')])
    setCursos(respCursos.data)
    setDisciplinas(respDisciplinas.data)
  }

  useEffect(() => {
    carregar().catch((error) => setErro(mensagemDeErro(error)))
  }, [])

  function abrir(curso) {
    setErroForm('')
    setForm(curso ? { ...curso } : vazio)
  }

  async function salvar(e) {
    e.preventDefault()
    const dados = { nome: form.nome, creditos: Number(form.creditos) }
    try {
      if (form.id) {
        await api.put(`/cursos/${form.id}`, dados)
      } else {
        await api.post('/cursos', dados)
      }
      setForm(null)
      carregar()
    } catch (error) {
      setErroForm(mensagemDeErro(error))
    }
  }

  async function excluir(curso) {
    if (!window.confirm(`Excluir o curso ${curso.nome}?`)) return
    setErro('')
    try {
      await api.delete(`/cursos/${curso.id}`)
      carregar()
    } catch (error) {
      setErro(mensagemDeErro(error))
    }
  }

  return (
    <>
      <div className="pagina-topo">
        <div>
          <h1>Cursos</h1>
          <p>Cada curso tem um número de créditos e é formado por várias disciplinas.</p>
        </div>
        <button className="botao" onClick={() => abrir(null)}>
          <Plus size={18} /> Novo curso
        </button>
      </div>

      {erro && <p className="erro">{erro}</p>}

      <div className="tabela-caixa">
        <table className="tabela">
          <thead>
            <tr>
              <th>Curso</th>
              <th className="numero">Créditos</th>
              <th className="numero">Disciplinas</th>
              <th></th>
            </tr>
          </thead>
          <tbody>
            {cursos.map((curso) => (
              <tr key={curso.id}>
                <td>{curso.nome}</td>
                <td className="numero">{curso.creditos}</td>
                <td className="numero">{disciplinas.filter((d) => d.cursoId === curso.id).length}</td>
                <td className="acoes">
                  <button onClick={() => abrir(curso)} title="Editar">
                    <Pencil size={16} />
                  </button>
                  <button className="perigo" onClick={() => excluir(curso)} title="Excluir">
                    <Trash2 size={16} />
                  </button>
                </td>
              </tr>
            ))}
            {cursos.length === 0 && (
              <tr>
                <td colSpan={4} className="vazio">
                  Nenhum curso cadastrado.
                </td>
              </tr>
            )}
          </tbody>
        </table>
      </div>

      {form && (
        <Modal titulo={form.id ? 'Editar curso' : 'Novo curso'} onFechar={() => setForm(null)}>
          <form className="formulario" onSubmit={salvar}>
            <label>
              Nome
              <input value={form.nome} onChange={(e) => setForm({ ...form, nome: e.target.value })} required />
            </label>
            <label>
              Créditos
              <input
                type="number"
                min="1"
                value={form.creditos}
                onChange={(e) => setForm({ ...form, creditos: e.target.value })}
                required
              />
            </label>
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

export default Cursos
