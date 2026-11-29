import { useEffect, useState } from 'react'
import api, { mensagemDeErro } from '../services/api'
import StatusBadge from './StatusBadge'
import { formatarData } from '../utils/formatar'
import '../css/Tabela.css'

function AlunosDaTurma({ turmaId }) {
  const [alunos, setAlunos] = useState(null)
  const [erro, setErro] = useState('')

  useEffect(() => {
    api
      .get(`/turmas/${turmaId}/alunos`)
      .then(({ data }) => setAlunos(data))
      .catch((error) => setErro(mensagemDeErro(error)))
  }, [turmaId])

  if (erro) return <p className="erro">{erro}</p>
  if (!alunos) return <p>Carregando...</p>

  return (
    <div className="tabela-caixa">
      <table className="tabela">
        <thead>
          <tr>
            <th>Matrícula</th>
            <th>Aluno</th>
            <th>Opção</th>
          </tr>
        </thead>
        <tbody>
          {alunos.map((a) => (
            <tr key={a.alunoId}>
              <td className="codigo">{a.matricula}</td>
              <td>
                {a.nome}
                <small>Matriculado em {formatarData(a.data)}</small>
              </td>
              <td>
                <StatusBadge status={a.tipo} />
              </td>
            </tr>
          ))}
          {alunos.length === 0 && (
            <tr>
              <td colSpan={3} className="vazio">
                Nenhum aluno matriculado.
              </td>
            </tr>
          )}
        </tbody>
      </table>
    </div>
  )
}

export default AlunosDaTurma
