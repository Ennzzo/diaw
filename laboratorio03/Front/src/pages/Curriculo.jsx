import { useEffect, useState } from 'react'
import { Lock, Plus, Trash2, Unlock, Users } from 'lucide-react'
import api, { mensagemDeErro } from '../services/api'
import Modal from '../components/Modal'
import StatusBadge from '../components/StatusBadge'
import BarraVagas from '../components/BarraVagas'
import AlunosDaTurma from '../components/AlunosDaTurma'
import '../css/Tabela.css'
import '../css/Formulario.css'
import '../css/Curriculo.css'

function Curriculo() {
  const [curriculos, setCurriculos] = useState([])
  const [selecionadoId, setSelecionadoId] = useState('')
  const [turmas, setTurmas] = useState([])
  const [disciplinas, setDisciplinas] = useState([])
  const [cursos, setCursos] = useState([])
  const [professores, setProfessores] = useState([])
  const [novoSemestre, setNovoSemestre] = useState(null)
  const [novaTurma, setNovaTurma] = useState(null)
  const [turmaAlunos, setTurmaAlunos] = useState(null)
  const [erro, setErro] = useState('')
  const [erroForm, setErroForm] = useState('')

  const selecionado = curriculos.find((c) => c.id === selecionadoId)

  async function carregarCurriculos(idParaSelecionar) {
    const { data } = await api.get('/curriculos')
    setCurriculos(data)
    if (data.length > 0) {
      setSelecionadoId(idParaSelecionar || data[0].id)
    }
  }

  async function carregarTurmas(id) {
    const { data } = await api.get(`/curriculos/${id}/turmas`)
    setTurmas(data)
  }

  useEffect(() => {
    Promise.all([api.get('/disciplinas'), api.get('/professores'), api.get('/cursos'), carregarCurriculos()])
      .then(([respDisciplinas, respProfessores, respCursos]) => {
        setDisciplinas(respDisciplinas.data)
        setProfessores(respProfessores.data)
        setCursos(respCursos.data)
      })
      .catch((error) => setErro(mensagemDeErro(error)))
  }, [])

  useEffect(() => {
    if (selecionadoId) {
      carregarTurmas(selecionadoId).catch((error) => setErro(mensagemDeErro(error)))
    }
  }, [selecionadoId])

  async function executar(acao) {
    setErro('')
    try {
      await acao()
    } catch (error) {
      setErro(mensagemDeErro(error))
    }
  }

  async function gerarCurriculo(e) {
    e.preventDefault()
    try {
      const { data } = await api.post('/curriculos', { semestre: novoSemestre })
      setNovoSemestre(null)
      carregarCurriculos(data.id)
    } catch (error) {
      setErroForm(mensagemDeErro(error))
    }
  }

  async function adicionarTurma(e) {
    e.preventDefault()
    try {
      await api.post(`/curriculos/${selecionadoId}/turmas`, novaTurma)
      setNovaTurma(null)
      carregarTurmas(selecionadoId)
    } catch (error) {
      setErroForm(mensagemDeErro(error))
    }
  }

  function abrirMatriculas() {
    if (!window.confirm(`Abrir o período de matrículas de ${selecionado.semestre}? Depois disso o currículo não pode mais ser alterado.`)) return
    executar(async () => {
      await api.patch(`/curriculos/${selecionadoId}/abrir`)
      await carregarCurriculos(selecionadoId)
    })
  }

  function encerrarMatriculas() {
    if (!window.confirm(`Encerrar as matrículas de ${selecionado.semestre}? Disciplinas com menos de 3 alunos serão canceladas.`)) return
    executar(async () => {
      await api.patch(`/curriculos/${selecionadoId}/encerrar`)
      await carregarCurriculos(selecionadoId)
      await carregarTurmas(selecionadoId)
    })
  }

  function removerTurma(turma) {
    if (!window.confirm(`Retirar ${turma.codigo} do currículo?`)) return
    executar(async () => {
      await api.delete(`/turmas/${turma.id}`)
      await carregarTurmas(selecionadoId)
    })
  }

  function nomeCurso(id) {
    const curso = cursos.find((c) => c.id === id)
    return curso ? curso.nome : ''
  }

  const disciplinasFora = disciplinas.filter((d) => !turmas.some((t) => t.disciplinaId === d.id))
  const totalMatriculas = turmas.reduce((soma, t) => soma + t.totalInscritos, 0)
  const abaixoDoMinimo = turmas.filter((t) => t.totalInscritos < 3).length

  return (
    <>
      <div className="pagina-topo">
        <div>
          <h1>Currículo do semestre</h1>
          <p>Defina as disciplinas oferecidas, abra e encerre o período de matrículas.</p>
        </div>
        <button
          className="botao botao-contorno"
          onClick={() => {
            setErroForm('')
            setNovoSemestre('')
          }}
        >
          <Plus size={18} /> Gerar currículo
        </button>
      </div>

      {erro && <p className="erro">{erro}</p>}

      {curriculos.length === 0 ? (
        <p className="curriculo-vazio">Nenhum currículo gerado ainda.</p>
      ) : (
        <>
          <div className="semestres" role="tablist">
            {curriculos.map((c) => (
              <button
                key={c.id}
                role="tab"
                aria-selected={c.id === selecionadoId}
                className={c.id === selecionadoId ? 'ativo' : ''}
                onClick={() => setSelecionadoId(c.id)}
              >
                {c.semestre}
              </button>
            ))}
          </div>

          {selecionado && (
            <section className="curriculo-cabecalho">
              <div className="curriculo-info">
                <div>
                  <span className="rotulo">Semestre</span>
                  <strong>{selecionado.semestre}</strong>
                </div>
                <div>
                  <span className="rotulo">Situação</span>
                  <StatusBadge status={selecionado.status} />
                </div>
                <div>
                  <span className="rotulo">Disciplinas</span>
                  <strong>{turmas.length}</strong>
                </div>
                <div>
                  <span className="rotulo">Matrículas</span>
                  <strong>{totalMatriculas}</strong>
                </div>
              </div>

              <div className="curriculo-acoes">
                {selecionado.status === 'EM_PREPARACAO' && (
                  <>
                    <button
                      className="botao botao-contorno"
                      onClick={() => {
                        setErroForm('')
                        setNovaTurma({ disciplinaId: '', professorId: '' })
                      }}
                    >
                      <Plus size={18} /> Adicionar disciplina
                    </button>
                    <button className="botao" onClick={abrirMatriculas} disabled={turmas.length === 0}>
                      <Unlock size={18} /> Abrir matrículas
                    </button>
                  </>
                )}
                {selecionado.status === 'MATRICULAS_ABERTAS' && (
                  <button className="botao" onClick={encerrarMatriculas}>
                    <Lock size={18} /> Encerrar matrículas
                  </button>
                )}
              </div>
            </section>
          )}

          {selecionado && selecionado.status === 'MATRICULAS_ABERTAS' && abaixoDoMinimo > 0 && (
            <p className="aviso curriculo-aviso">
              {abaixoDoMinimo} disciplina(s) ainda têm menos de 3 alunos e serão canceladas se o período for
              encerrado agora.
            </p>
          )}

          <div className="tabela-caixa">
            <table className="tabela">
              <thead>
                <tr>
                  <th>Código</th>
                  <th>Disciplina</th>
                  <th className="esconde-celular">Professor</th>
                  <th>Inscritos</th>
                  <th>Situação</th>
                  <th></th>
                </tr>
              </thead>
              <tbody>
                {turmas.map((t) => (
                  <tr key={t.id}>
                    <td className="codigo">{t.codigo}</td>
                    <td>
                      {t.disciplina}
                      <small>
                        {nomeCurso(t.cursoId)} · {t.creditos} créditos
                      </small>
                    </td>
                    <td className="esconde-celular">{t.professor}</td>
                    <td>
                      <BarraVagas inscritos={t.totalInscritos} />
                    </td>
                    <td>
                      <StatusBadge status={t.status} />
                    </td>
                    <td className="acoes">
                      <button onClick={() => setTurmaAlunos(t)} title="Ver alunos">
                        <Users size={16} />
                      </button>
                      {selecionado.status === 'EM_PREPARACAO' && (
                        <button className="perigo" onClick={() => removerTurma(t)} title="Retirar do currículo">
                          <Trash2 size={16} />
                        </button>
                      )}
                    </td>
                  </tr>
                ))}
                {turmas.length === 0 && (
                  <tr>
                    <td colSpan={6} className="vazio">
                      Nenhuma disciplina neste currículo. Use "Adicionar disciplina".
                    </td>
                  </tr>
                )}
              </tbody>
            </table>
          </div>
        </>
      )}

      {novoSemestre !== null && (
        <Modal titulo="Gerar currículo" onFechar={() => setNovoSemestre(null)}>
          <form className="formulario" onSubmit={gerarCurriculo}>
            <label>
              Semestre
              <input
                value={novoSemestre}
                onChange={(e) => setNovoSemestre(e.target.value)}
                placeholder="2027/2"
                pattern="\d{4}/[12]"
                title="Use o formato 2027/2"
                required
              />
            </label>
            {erroForm && <p className="erro">{erroForm}</p>}
            <div className="formulario-botoes">
              <button type="button" className="botao botao-contorno" onClick={() => setNovoSemestre(null)}>
                Cancelar
              </button>
              <button className="botao">Gerar</button>
            </div>
          </form>
        </Modal>
      )}

      {novaTurma && (
        <Modal titulo="Adicionar disciplina ao currículo" onFechar={() => setNovaTurma(null)}>
          <form className="formulario" onSubmit={adicionarTurma}>
            <label>
              Disciplina
              <select
                value={novaTurma.disciplinaId}
                onChange={(e) => setNovaTurma({ ...novaTurma, disciplinaId: e.target.value })}
                required
              >
                <option value="">Selecione</option>
                {disciplinasFora.map((d) => (
                  <option key={d.id} value={d.id}>
                    {d.codigo} - {d.nome}
                  </option>
                ))}
              </select>
            </label>
            <label>
              Professor
              <select
                value={novaTurma.professorId}
                onChange={(e) => setNovaTurma({ ...novaTurma, professorId: e.target.value })}
                required
              >
                <option value="">Selecione</option>
                {professores.map((p) => (
                  <option key={p.id} value={p.id}>
                    {p.nome}
                  </option>
                ))}
              </select>
            </label>
            {erroForm && <p className="erro">{erroForm}</p>}
            <div className="formulario-botoes">
              <button type="button" className="botao botao-contorno" onClick={() => setNovaTurma(null)}>
                Cancelar
              </button>
              <button className="botao">Adicionar</button>
            </div>
          </form>
        </Modal>
      )}

      {turmaAlunos && (
        <Modal titulo={`${turmaAlunos.codigo} · ${turmaAlunos.disciplina}`} onFechar={() => setTurmaAlunos(null)}>
          <AlunosDaTurma turmaId={turmaAlunos.id} />
        </Modal>
      )}
    </>
  )
}

export default Curriculo
