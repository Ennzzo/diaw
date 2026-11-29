import { BookOpen, CalendarRange, ClipboardList, Library, Presentation, Receipt, Users } from 'lucide-react'

const menuPorPerfil = {
  SECRETARIA: [
    { para: '/curriculo', texto: 'Currículo', icone: CalendarRange },
    { para: '/cursos', texto: 'Cursos', icone: Library },
    { para: '/disciplinas', texto: 'Disciplinas', icone: BookOpen },
    { para: '/professores', texto: 'Professores', icone: Presentation },
    { para: '/alunos', texto: 'Alunos', icone: Users },
    { para: '/cobrancas', texto: 'Cobranças', icone: Receipt },
  ],
  ALUNO: [
    { para: '/matricula', texto: 'Matrícula', icone: ClipboardList },
    { para: '/minhas-cobrancas', texto: 'Cobranças', icone: Receipt },
  ],
  PROFESSOR: [{ para: '/turmas', texto: 'Minhas turmas', icone: Presentation }],
}

export default menuPorPerfil
