import { useEffect, useState } from 'react'
import api, { mensagemDeErro } from '../services/api'
import { useAuth } from '../context/AuthContext'
import { formatarData, formatarMoeda } from '../utils/formatar'
import '../css/Tabela.css'
import '../css/Cobrancas.css'

// a secretaria ve as cobrancas de todos os alunos, o aluno so as dele
function Cobrancas() {
  const { usuario } = useAuth()
  const ehAluno = usuario.perfil === 'ALUNO'
  const [cobrancas, setCobrancas] = useState([])
  const [semestre, setSemestre] = useState('')
  const [erro, setErro] = useState('')

  useEffect(() => {
    api
      .get(ehAluno ? '/cobrancas/minhas' : '/cobrancas')
      .then(({ data }) => setCobrancas(data))
      .catch((error) => setErro(mensagemDeErro(error)))
  }, [ehAluno])

  const semestres = [...new Set(cobrancas.map((c) => c.semestre))]
  const filtradas = cobrancas.filter((c) => !semestre || c.semestre === semestre)
  const total = filtradas.reduce((soma, c) => soma + c.valorTotal, 0)

  return (
    <>
      <div className="pagina-topo">
        <div>
          <h1>Cobranças</h1>
          <p>
            {ehAluno
              ? 'Valor das disciplinas em que você está matriculado, enviado ao sistema de cobranças.'
              : 'Cobranças enviadas ao sistema de cobranças a cada matrícula ou cancelamento.'}
          </p>
        </div>
      </div>

      {erro && <p className="erro">{erro}</p>}

      {!ehAluno && semestres.length > 1 && (
        <div className="filtros">
          <select value={semestre} onChange={(e) => setSemestre(e.target.value)}>
            <option value="">Todos os semestres</option>
            {semestres.map((s) => (
              <option key={s}>{s}</option>
            ))}
          </select>
        </div>
      )}

      {ehAluno ? (
        <div className="cobrancas-lista">
          {filtradas.map((c) => (
            <section key={c.id} className="cobranca">
              <header>
                <div>
                  <span className="rotulo">Semestre</span>
                  <h2>{c.semestre}</h2>
                </div>
                <div className="cobranca-total">
                  <span className="rotulo">Total</span>
                  <strong>{formatarMoeda(c.valorTotal)}</strong>
                </div>
              </header>
              <table className="tabela">
                <tbody>
                  {c.itens.map((item) => (
                    <tr key={item.disciplina}>
                      <td>
                        {item.disciplina}
                        <small>{item.creditos} créditos</small>
                      </td>
                      <td className="numero">{formatarMoeda(item.valor)}</td>
                    </tr>
                  ))}
                </tbody>
              </table>
              <footer>Atualizada em {formatarData(c.atualizadoEm)}</footer>
            </section>
          ))}
          {filtradas.length === 0 && <p className="cobrancas-vazio">Nenhuma cobrança por enquanto.</p>}
        </div>
      ) : (
        <div className="tabela-caixa">
          <table className="tabela">
            <thead>
              <tr>
                <th>Aluno</th>
                <th>Semestre</th>
                <th className="numero">Disciplinas</th>
                <th className="numero">Valor</th>
              </tr>
            </thead>
            <tbody>
              {filtradas.map((c) => (
                <tr key={c.id}>
                  <td>
                    {c.aluno}
                    <small>{c.matricula}</small>
                  </td>
                  <td>{c.semestre}</td>
                  <td className="numero">{c.itens.length}</td>
                  <td className="numero">{formatarMoeda(c.valorTotal)}</td>
                </tr>
              ))}
              {filtradas.length === 0 && (
                <tr>
                  <td colSpan={4} className="vazio">
                    Nenhuma cobrança gerada.
                  </td>
                </tr>
              )}
            </tbody>
            {filtradas.length > 0 && (
              <tfoot>
                <tr>
                  <td colSpan={3}>Total</td>
                  <td className="numero">{formatarMoeda(total)}</td>
                </tr>
              </tfoot>
            )}
          </table>
        </div>
      )}
    </>
  )
}

export default Cobrancas
