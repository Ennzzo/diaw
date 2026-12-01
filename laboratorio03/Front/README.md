# Front-end - Sistema de Matrículas (React + Vite) 

## Descrição

Interface do sistema de matrículas feita com **React 19** e **Vite**. Consome a API Spring Boot com **Axios** e guarda o token JWT no `localStorage`. Cada perfil (secretaria, aluno e professor) tem o seu menu e as suas telas.

## Telas

| Rota | Perfil | O que faz |
|---|---|---|
| `/login` | todos | Login com usuário e senha |
| `/curriculo` | secretaria | Gera o currículo do semestre, adiciona disciplinas e abre/encerra as matrículas |
| `/cursos`, `/disciplinas` | secretaria | Cadastro de cursos e disciplinas |
| `/professores`, `/alunos` | secretaria | Cadastro de professores e alunos |
| `/cobrancas` | secretaria | Cobranças de todos os alunos |
| `/matricula` | aluno | Matrícula em obrigatórias e optativas e cancelamento |
| `/minhas-cobrancas` | aluno | Valor do semestre |
| `/turmas` | professor | Alunos matriculados em cada disciplina |
| qualquer outra | todos | Página 404 ("não consta nos registros da secretaria") |

## Estilo

- CSS puro, com um arquivo por componente ou tela em `src/css`.
- Cores em variáveis CSS (`src/index.css`); o tema escuro só troca os valores (`[data-tema='escuro']`).
- Identidade de secretaria acadêmica: azul-tinta e papel, selo circular, situações no estilo de carimbo e fio duplo no cabeçalho das páginas.
- Fontes do Google Fonts: Fraunces (títulos), IBM Plex Sans (texto) e IBM Plex Mono (códigos de disciplina, números de matrícula e semestres). Ícones do Lucide.
- Indicador de conexão (`StatusIntegracao` + hook `useStatusIntegracao`): consulta `/api/status` e tenta de novo a cada 5 segundos enquanto a API do Render acorda.

## Como rodar

```bash
npm install
npm run dev        # só o front, em http://localhost:5173
npm run dev:all    # back + front no mesmo terminal (Windows: npm run dev:all:windows)
npm run build      # gera a pasta dist
npm run lint       # oxlint
```

A URL da API vem de `VITE_API_URL` (ver `.env.example`). Sem ela, o front usa `http://localhost:8080`.

## Deploy na Vercel

1. **Add New > Project**, escolha o repositório `diaw` e defina **Root Directory** como `laboratorio03/Front`.
2. Em **Environment Variables**, cadastre `VITE_API_URL` com a URL do back no Render (sem barra no final).
3. O `vercel.json` redireciona todas as rotas para o `index.html`, para o React Router funcionar ao recarregar a página.
