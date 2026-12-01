import { Link } from 'react-router-dom'
import Selo from '../components/Selo'
import '../css/NaoEncontrada.css'

// rota inexistente (ex.: /matriculaa)
function NaoEncontrada() {
  return (
    <section className="nao-encontrada">
      <Selo tamanho={56} />
      <p className="mono">Erro 404 · Protocolo não encontrado</p>
      <h1>Esta página não consta nos registros da secretaria.</h1>
      <Link to="/" className="botao">
        Voltar ao início
      </Link>
    </section>
  )
}

export default NaoEncontrada
