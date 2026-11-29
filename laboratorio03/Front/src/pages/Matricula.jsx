import { useEffect, useState } from 'react'
import { X } from 'lucide-react'
import api, { mensagemDeErro } from '../services/api'
import { useAuth } from '../context/AuthContext'
import StatusBadge from '../components/StatusBadge'
import '../css/Tabela.css'
import '../css/Matricula.css'

const LIMITES = { OBRIGATORIA: 4, OPTATIVA: 2 }

function Matricula() {
  const { usuario } = useAuth()
  const [curriculo, setCurriculo] = useState(null)
  const [turmas, setTurmas] = useState([])
  const [matriculas, setMatriculas] = useState([])
  const [carregando, setCarregando] = useState(true)
  const [erro, setErro] = useState('')
  const [enviando, setEnviando] = useState(false)

  async function carregarMatriculas() {
    const { data } = await api.get('/matriculas')
    setMatriculas(data)
  }

  async function carregar() {
    await carregarMatriculas()
    try {
      const { data } = await api.get('/curriculos/aberto')
      setCurriculo(data)
      const resp = await api.get(`/curriculos/${data.id}/turmas`)
      setTurmas(resp.data.filter((t) => t.cursoId === usuario.cursoId))
    } catch (error) {
      // 404 aqui so quer dizer que nao ha periodo aberto
      if (error.response && error.response.status === 404) {
        setCurriculo(null)
      } else {
        throw error
      }
    }
  }

  useEffect(() => {
    carregar()
      .catch((error) => setErro(mensagemDeErro(error)))
      .finally(() => setCarregando(false))
  }, [])

  async function enviar(acao) {
    setErro('')
    setEnviando(true)
    try {
      await acao()
      await carregarMatriculas()
      const resp = await api.get(`/curriculos/${curriculo.id}/turmas`)
      setTurmas(resp.data.filter((t) => t.cursoId === usuario.cursoId))
    } catch (error) {
      setErro(mensagemDeErro(error))
    } finally {
      setEnviando(false)
    }
  }

  function matricular(turma, tipo) {
    enviar(() => api.post('/matriculas', { turmaId: turma.id, tipo }))
  }

  function cancelar(matricula) {
    if (!window.confirm(`Cancelar a matrícula em ${matricula.turma.disciplina}?`)) return
    enviar(() => api.patch(`/matriculas/${matricula.id}/cancelar`))
  }

  if (carregando) return <p>Carregando...</p>

  const doSemestre = matriculas.filter((m) => curriculo && m.curriculoId === curriculo.id && m.status === 'ATIVA')
  const usadas = (tipo) => doSemestre.filter((m) => m.tipo === tipo).length
  const matriculaNaTurma = (turmaId) => doSemestre.find((m) => m.turma.id === turmaId)
  const historico = matriculas.filter((m) => !doSemestre.includes(m))
  const creditos = doSemestre.reduce((soma, m) => soma + m.turma.creditos, 0)

  return (
    <>
      <div className="pagina-topo">
        <div>
          <h1>Matrícula</h1>
          <p>
            {curriculo
              ? `Período de matrículas de ${curriculo.semestre} aberto. Escolha até 4 disciplinas obrigatórias e 2 optativas.`
              : 'Não há período de matrículas aberto no momento.'}
          </p>
        </div>
      </div>

      {erro && <p className="erro matricula-erro">{erro}</p>}

      {curriculo && (
        <>
          <section className="resumo">
            {['OBRIGATORIA', 'OPTATIVA'].map((tipo) => (
              <div key={tipo} className="resumo-item">
                <span className="rotulo">{tipo === 'OBRIGATORIA' ? '1ª opção (obrigatórias)' : 'Optativas'}</span>
                <strong>
                  {usadas(tipo)}
                  <small> de {LIMITES[tipo]}</small>
                </strong>
                <div className="resumo-casas">
                  {Array.from({ length: LIMITES[tipo] }, (_, i) => (
                    <span key={i} className={i < usadas(tipo) ? 'cheia' : ''} />
                  ))}
                </div>
              </div>
            ))}
            <div className="resumo-item">
              <span className="rotulo">Créditos no semestre</span>
              <strong>{creditos}</strong>
            </div>
          </section>

          <h2 className="secao-titulo">Disciplinas oferecidas</h2>
          <div className="tabela-caixa">
            <table className="tabela">
              <thead>
                <tr>
                  <th>Código</th>
                  <th>Disciplina</th>
                  <th className="numero">Vagas</th>
                  <th className="esconde-celular">Situação</th>
                  <th className="acoes">Matricular</th>
                </tr>
              </thead>
              <tbody>
                {turmas.map((t) => {
                  const minha = matriculaNaTurma(t.id)
                  return (
                    <tr key={t.id} className={minha ? 'linha-minha' : ''}>
                      <td className="codigo">{t.codigo}</td>
                      <td>
                        {t.disciplina}
                        <small>
                          {t.professor} · {t.creditos} créditos
                        </small>
                      </td>
                      <td className="numero">{t.vagas}</td>
                      <td className="esconde-celular">
                        <StatusBadge status={t.status} />
                      </td>
                      <td className="acoes">
                        {minha ? (
                          <span className="ja-matriculado">
                            Matriculado · {minha.tipo === 'OBRIGATORIA' ? 'obrigatória' : 'optativa'}
                          </span>
                        ) : (
                          <div className="botoes-matricula">
                            <button
                              className="botao"
                              disabled={enviando || t.status !== 'ABERTA' || usadas('OBRIGATORIA') >= 4}
                              onClick={() => matricular(t, 'OBRIGATORIA')}
                            >
                              Obrigatória
                            </button>
                            <button
                              className="botao botao-contorno"
                              disabled={enviando || t.status !== 'ABERTA' || usadas('OPTATIVA') >= 2}
                              onClick={() => matricular(t, 'OPTATIVA')}
                            >
                              Optativa
                            </button>
                          </div>
                        )}
                      </td>
                    </tr>
                  )
                })}
                {turmas.length === 0 && (
                  <tr>
                    <td colSpan={5} className="vazio">
                      Nenhuma disciplina do seu curso foi oferecida neste semestre.
                    </td>
                  </tr>
                )}
              </tbody>
            </table>
          </div>

          <h2 className="secao-titulo">Minhas matrículas em {curriculo.semestre}</h2>
          <div className="tabela-caixa">
            <table className="tabela">
              <thead>
                <tr>
                  <th>Código</th>
                  <th>Disciplina</th>
                  <th>Opção</th>
                  <th></th>
                </tr>
              </thead>
              <tbody>
                {doSemestre.map((m) => (
                  <tr key={m.id}>
                    <td className="codigo">{m.turma.codigo}</td>
                    <td>
                      {m.turma.disciplina}
                      <small>{m.turma.professor}</small>
                    </td>
                    <td>
                      <StatusBadge status={m.tipo} />
                    </td>
                    <td className="acoes">
                      <button className="perigo" disabled={enviando} onClick={() => cancelar(m)} title="Cancelar matrícula">
                        <X size={16} /> <span>Cancelar</span>
                      </button>
                    </td>
                  </tr>
                ))}
                {doSemestre.length === 0 && (
                  <tr>
                    <td colSpan={4} className="vazio">
                      Você ainda não se matriculou em nenhuma disciplina.
                    </td>
                  </tr>
                )}
              </tbody>
            </table>
          </div>
        </>
      )}

      {historico.length > 0 && (
        <>
          <h2 className="secao-titulo">Histórico</h2>
          <div className="tabela-caixa">
            <table className="tabela">
              <thead>
                <tr>
                  <th>Código</th>
                  <th>Disciplina</th>
                  <th>Matrícula</th>
                  <th>Disciplina no semestre</th>
                </tr>
              </thead>
              <tbody>
                {historico.map((m) => (
                  <tr key={m.id}>
                    <td className="codigo">{m.turma.codigo}</td>
                    <td>
                      {m.turma.disciplina}
                      <small>{m.tipo === 'OBRIGATORIA' ? 'Obrigatória' : 'Optativa'}</small>
                    </td>
                    <td>
                      <StatusBadge status={m.status} />
                    </td>
                    <td>
                      <StatusBadge status={m.turma.status} />
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </>
      )}
    </>
  )
}

export default Matricula
