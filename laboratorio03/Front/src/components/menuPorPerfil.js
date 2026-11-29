import { BookOpen, Library } from 'lucide-react'

const menuPorPerfil = {
  SECRETARIA: [
    { para: '/cursos', texto: 'Cursos', icone: Library },
    { para: '/disciplinas', texto: 'Disciplinas', icone: BookOpen },
  ],
  ALUNO: [],
  PROFESSOR: [],
}

export default menuPorPerfil
