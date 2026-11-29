import { BookOpen, CalendarRange, ClipboardList, Library, Presentation, Users } from 'lucide-react'

const menuPorPerfil = {
  SECRETARIA: [
    { para: '/curriculo', texto: 'Currículo', icone: CalendarRange },
    { para: '/cursos', texto: 'Cursos', icone: Library },
    { para: '/disciplinas', texto: 'Disciplinas', icone: BookOpen },
    { para: '/professores', texto: 'Professores', icone: Presentation },
    { para: '/alunos', texto: 'Alunos', icone: Users },
  ],
  ALUNO: [{ para: '/matricula', texto: 'Matrícula', icone: ClipboardList }],
  PROFESSOR: [],
}

export default menuPorPerfil
