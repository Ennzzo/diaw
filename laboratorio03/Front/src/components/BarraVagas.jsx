import '../css/BarraVagas.css'

const MAXIMO = 60
const MINIMO = 3

function BarraVagas({ inscritos }) {
  return (
    <div className="barra-vagas" title={`${inscritos} de ${MAXIMO} vagas ocupadas`}>
      <span className="barra-vagas-numero">
        {inscritos}
        <small>/{MAXIMO}</small>
      </span>
      <div className="barra-vagas-trilho">
        <div
          className={`barra-vagas-preenchido ${inscritos < MINIMO ? 'abaixo-minimo' : ''}`}
          style={{ width: `${(inscritos / MAXIMO) * 100}%` }}
        />
        <div className="barra-vagas-minimo" style={{ left: `${(MINIMO / MAXIMO) * 100}%` }} />
      </div>
    </div>
  )
}

export default BarraVagas
