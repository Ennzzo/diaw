import { useEffect, useState } from 'react'
import { Pencil, Plus, Trash2 } from 'lucide-react'
import api, { mensagemDeErro } from '../services/api'
import Modal from '../components/Modal'
import '../css/Tabela.css'
import '../css/Formulario.css'

const vazio = { codigo: '', nome: '', creditos: '', cursoId: '' }

function Disciplinas() {
  const [disciplinas, setDisciplinas] = useState([])
  const [cursos, setCursos] = useState([])
  const [filtroCurso, setFiltroCurso] = useState('')
  const [busca, setBusca] = useState('')
  const [form, setForm] = useState(null)
  const [erro, setErro] = useState('')
  const [erroForm, setErroForm] = useState('')

  async function carregar() {
    const [respDisciplinas, respCursos] = await Promise.all([api.get('/disciplinas'), api.get('/cursos')])
    setDisciplinas(respDisciplinas.data)
    setCursos(respCursos.data)
  }

  useEffect(() => {
    carregar().catch((error) => setErro(mensagemDeErro(error)))
  }, [])

  function nomeCurso(id) {
    const curso = cursos.find((c) => c.id === id)
    return curso ? curso.nome : '-'
  }

  function abrir(disciplina) {
    setErroForm('')
    setForm(disciplina ? { ...disciplina } : { ...vazio, cursoId: filtroCurso })
  }

  async function salvar(e) {
    e.preventDefault()
    const dados = { ...form, creditos: Number(form.creditos) }
    try {
      if (form.id) {
        await api.put(`/disciplinas/${form.id}`, dados)
      } else {
        await api.post('/disciplinas', dados)
      }
      setForm(null)
      carregar()
    } catch (error) {
      setErroForm(mensagemDeErro(error))
    }
  }

  async function excluir(disciplina) {
    if (!window.confirm(`Excluir a disciplina ${disciplina.codigo}?`)) return
    setErro('')
    try {
      await api.delete(`/disciplinas/${disciplina.id}`)
      carregar()
    } catch (error) {
      setErro(mensagemDeErro(error))
    }
  }

  const termo = busca.trim().toLowerCase()
  const filtradas = disciplinas.filter(
    (d) =>
      (!filtroCurso || d.cursoId === filtroCurso) &&
      (d.nome.toLowerCase().includes(termo) || d.codigo.toLowerCase().includes(termo))
  )

  return (
    <>
      <div className="pagina-topo">
        <div>
          <h1>Disciplinas</h1>
          <p>Disciplinas que podem ser oferecidas no currículo de cada semestre.</p>
        </div>
        <button className="botao" onClick={() => abrir(null)}>
          <Plus size={18} /> Nova disciplina
        </button>
      </div>

      {erro && <p className="erro">{erro}</p>}

      <div className="filtros">
        <input placeholder="Buscar por código ou nome" value={busca} onChange={(e) => setBusca(e.target.value)} />
        <select value={filtroCurso} onChange={(e) => setFiltroCurso(e.target.value)}>
          <option value="">Todos os cursos</option>
          {cursos.map((c) => (
            <option key={c.id} value={c.id}>
              {c.nome}
            </option>
          ))}
        </select>
      </div>

      <div className="tabela-caixa">
        <table className="tabela">
          <thead>
            <tr>
              <th>Código</th>
              <th>Disciplina</th>
              <th className="numero">Créditos</th>
              <th></th>
            </tr>
          </thead>
          <tbody>
            {filtradas.map((d) => (
              <tr key={d.id}>
                <td className="codigo">{d.codigo}</td>
                <td>
                  {d.nome}
                  <small>{nomeCurso(d.cursoId)}</small>
                </td>
                <td className="numero">{d.creditos}</td>
                <td className="acoes">
                  <button onClick={() => abrir(d)} title="Editar">
                    <Pencil size={16} />
                  </button>
                  <button className="perigo" onClick={() => excluir(d)} title="Excluir">
                    <Trash2 size={16} />
                  </button>
                </td>
              </tr>
            ))}
            {filtradas.length === 0 && (
              <tr>
                <td colSpan={4} className="vazio">
                  Nenhuma disciplina encontrada.
                </td>
              </tr>
            )}
          </tbody>
        </table>
      </div>

      {form && (
        <Modal titulo={form.id ? 'Editar disciplina' : 'Nova disciplina'} onFechar={() => setForm(null)}>
          <form className="formulario" onSubmit={salvar}>
            <div className="formulario-linha">
              <label>
                Código
                <input
                  value={form.codigo}
                  onChange={(e) => setForm({ ...form, codigo: e.target.value })}
                  placeholder="ES203"
                  required
                />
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
            </div>
            <label>
              Nome
              <input value={form.nome} onChange={(e) => setForm({ ...form, nome: e.target.value })} required />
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

export default Disciplinas
