import { useEffect, useState } from 'react'
import api, { mensagemDeErro } from '../services/api'
import StatusBadge from '../components/StatusBadge'
import BarraVagas from '../components/BarraVagas'
import AlunosDaTurma from '../components/AlunosDaTurma'
import '../css/MinhasTurmas.css'

function MinhasTurmas() {
  const [turmas, setTurmas] = useState([])
  const [curriculos, setCurriculos] = useState([])
  const [selecionadaId, setSelecionadaId] = useState('')
  const [erro, setErro] = useState('')

  useEffect(() => {
    Promise.all([api.get('/turmas/minhas'), api.get('/curriculos')])
      .then(([respTurmas, respCurriculos]) => {
        setTurmas(respTurmas.data)
        setCurriculos(respCurriculos.data)
        if (respTurmas.data.length > 0) {
          setSelecionadaId(respTurmas.data[0].id)
        }
      })
      .catch((error) => setErro(mensagemDeErro(error)))
  }, [])

  const selecionada = turmas.find((t) => t.id === selecionadaId)

  return (
    <>
      <div className="pagina-topo">
        <div>
          <h1>Minhas turmas</h1>
          <p>Escolha uma disciplina para ver os alunos matriculados.</p>
        </div>
      </div>

      {erro && <p className="erro">{erro}</p>}

      {curriculos.length > 0 && turmas.length === 0 && <p>Você ainda não tem turmas em nenhum currículo.</p>}

      <div className="turmas">
        <div className="turmas-lista">
          {curriculos.map((curriculo) => {
            const doSemestre = turmas.filter((t) => t.curriculoId === curriculo.id)
            if (doSemestre.length === 0) return null
            return (
              <div key={curriculo.id} className="turmas-semestre">
                <span className="rotulo">
                  {curriculo.semestre} · <StatusBadge status={curriculo.status} />
                </span>
                {doSemestre.map((t) => (
                  <button
                    key={t.id}
                    className={`turma-item ${t.id === selecionadaId ? 'ativo' : ''}`}
                    onClick={() => setSelecionadaId(t.id)}
                  >
                    <span className="turma-codigo">{t.codigo}</span>
                    <span className="turma-nome">{t.disciplina}</span>
                    <span className="turma-inscritos">
                      {t.totalInscritos} {t.totalInscritos === 1 ? 'aluno' : 'alunos'}
                    </span>
                  </button>
                ))}
              </div>
            )
          })}
        </div>

        {selecionada && (
          <section className="turma-detalhe">
            <header>
              <div>
                <span className="rotulo">{selecionada.codigo}</span>
                <h2>{selecionada.disciplina}</h2>
              </div>
              <StatusBadge status={selecionada.status} />
            </header>
            <BarraVagas inscritos={selecionada.totalInscritos} />
            <AlunosDaTurma turmaId={selecionada.id} />
          </section>
        )}
      </div>
    </>
  )
}

export default MinhasTurmas
