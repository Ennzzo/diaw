# Sistema de Matrículas

> [!NOTE]
> Sistema web de matrículas de uma universidade: a secretaria monta o currículo de cada semestre, os alunos se matriculam nas disciplinas e os professores consultam quem está inscrito nas suas turmas.

<table>
  <tr>
    <td width="800px">
      <div align="justify">
        Este projeto foi desenvolvido no <b>Laboratório 03</b> da disciplina de <b>Desenvolvimento e Integração de Aplicações Web (DIAW)</b> do curso de Engenharia de Software da PUC Minas. Todo o sistema exige login. A <i>secretaria</i> cadastra cursos, disciplinas, professores e alunos, gera o currículo do semestre e controla o período de matrículas. O <i>aluno</i> escolhe até 4 disciplinas obrigatórias e 2 optativas, e o <i>sistema de cobranças</i> é notificado a cada matrícula. O <i>professor</i> vê os alunos matriculados em cada disciplina.
      </div>
    </td>
    <td>
      <div>
        <img src="https://joaopauloaramuni.github.io/image/logo_ES_vertical.png" alt="Logo do Projeto" width="120px"/>
      </div>
    </td>
  </tr>
</table>

---

## Status do Projeto

![Java](https://img.shields.io/badge/Java-25-007396?logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.0.9-6DB33F?logo=springboot&logoColor=white)
![React](https://img.shields.io/badge/React-19-61DAFB?logo=react&logoColor=black)
![Vite](https://img.shields.io/badge/Vite-8-646CFF?logo=vite&logoColor=white)
![MongoDB](https://img.shields.io/badge/MongoDB-Atlas-47A248?logo=mongodb&logoColor=white)
![Status](https://img.shields.io/badge/status-protótipo%20concluído-blue)

---

## Índice
- [Links Úteis](#links-úteis)
- [Sobre o Projeto](#sobre-o-projeto)
- [Histórias de Usuário](#histórias-de-usuário)
- [Funcionalidades Principais](#funcionalidades-principais)
- [Tecnologias Utilizadas](#tecnologias-utilizadas)
- [Arquitetura](#arquitetura)
- [Instalação e Execução](#instalação-e-execução)
- [Onde ficam os dados](#onde-ficam-os-dados)
- [Estrutura de Pastas](#estrutura-de-pastas)
- [Demonstração](#demonstração)
- [Testes](#testes)
- [Documentações utilizadas](#documentações-utilizadas)
- [Autores](#autores)
- [Licença](#licença)

---

## Links Úteis

- **Front-end (Vercel):** https://sistema-matriculas-one.vercel.app
- **API (Render):** https://sistema-matriculas-api-gcbh.onrender.com (`/api/status` mostra se a API e o MongoDB estão no ar)
- [README do Back-end](Back/README.md) · [README do Front-end](Front/README.md)
- [Diagramas UML](docs/)

---

## Sobre o Projeto

Uma universidade quer informatizar o seu sistema de matrículas. As regras do enunciado e onde cada uma foi implementada:

| Regra | Onde |
|---|---|
| Cada curso tem nome, número de créditos e é formado por várias disciplinas | `Curso` e `Disciplina` (com `cursoId`) |
| A secretaria gera o currículo de cada semestre | `Curriculo` + `Turma` (disciplina oferecida no semestre, com o professor) |
| O aluno se matricula em **4 disciplinas obrigatórias** (1ª opção) e **2 optativas** | `TipoMatricula.getLimite()` e `MatriculaService.matricular()` |
| Matrícula e cancelamento só durante o **período de matrículas** | `Curriculo.matriculasAbertas()` |
| Máximo de **60 alunos** por disciplina; ao chegar a 60, as matrículas nela se encerram | `Turma.adicionarInscrito()` (status `LOTADA`) |
| No fim do período, a disciplina com **menos de 3 alunos** é cancelada | `Turma.fecharPeriodo()` e `CurriculoService.encerrarMatriculas()` |
| O **sistema de cobranças** é notificado depois da matrícula | `CobrancaService.notificar()` |
| Professores veem os alunos matriculados em cada disciplina | `TurmaService.listarAlunos()` |
| Todos os usuários têm senha para o login | `Usuario` + Spring Security com JWT (senhas com BCrypt) |

---

## Histórias de Usuário

As histórias também estão em [docs/historias-usuario.md](docs/historias-usuario.md) e os casos de uso em [docs/casos-de-uso.md](docs/casos-de-uso.md).

| # | História | Critérios de aceitação |
|---|---|---|
| HU01 | Como **usuário** (aluno, professor ou secretaria), quero entrar com usuário e senha para acessar o sistema. | Sem login nenhuma tela é acessível; cada perfil só vê as suas telas. |
| HU02 | Como **secretaria**, quero cadastrar cursos com nome e número de créditos. | Curso com disciplinas ou alunos não pode ser excluído. |
| HU03 | Como **secretaria**, quero cadastrar disciplinas (código, nome e créditos) ligadas a um curso. | O código não pode repetir. |
| HU04 | Como **secretaria**, quero cadastrar professores e alunos com login e senha. | O login não repete entre nenhum usuário; senha criptografada. |
| HU05 | Como **secretaria**, quero gerar o currículo de cada semestre escolhendo as disciplinas e o professor de cada uma. | Só pode ser alterado antes de abrir as matrículas. |
| HU06 | Como **secretaria**, quero abrir e encerrar o período de matrículas. | Só um período aberto por vez; ao encerrar, disciplina com menos de 3 alunos é cancelada. |
| HU07 | Como **aluno**, quero me matricular nas disciplinas do meu curso durante o período de matrículas. | Até 4 obrigatórias e 2 optativas; máximo de 60 alunos por disciplina; sem matrícula repetida. |
| HU08 | Como **aluno**, quero cancelar uma matrícula feita anteriormente. | Só com o período aberto; a vaga volta a ficar disponível. |
| HU09 | Como **aluno**, quero ver o valor que será cobrado pelas disciplinas do semestre. | O sistema de cobranças é notificado a cada matrícula ou cancelamento; disciplina cancelada não é cobrada. |
| HU10 | Como **professor**, quero ver os alunos matriculados em cada disciplina que leciono. | O professor só vê as próprias turmas. |

---

## Funcionalidades Principais

- **Login** com usuário e senha para secretaria, alunos e professores (JWT). Cada perfil tem o seu menu.
- **Cadastros da secretaria:** cursos, disciplinas (com busca e filtro por curso), professores e alunos.
- **Currículo do semestre:** a secretaria gera o currículo, escolhe as disciplinas oferecidas e o professor de cada uma.
- **Período de matrículas:** abrir e encerrar. Ao encerrar, disciplinas com 3 ou mais alunos ficam **ativas** e as outras são **canceladas** (com aviso antes de encerrar).
- **Matrícula do aluno:** contador de obrigatórias (x de 4) e optativas (x de 2), vagas restantes de cada disciplina e cancelamento de matrícula.
- **Cobranças:** a cada matrícula ou cancelamento o sistema de cobranças recalcula o valor do semestre (R$ 95,00 por crédito, configurável em `app.cobranca.valor-credito`).
- **Professor:** lista das suas turmas por semestre e os alunos matriculados em cada uma.
- **Tema escuro** (salvo no navegador) e layout para **celular, tablet e desktop**.
- **Indicador de conexão** com a API e o MongoDB Atlas no login e no menu (tenta de novo enquanto o Render acorda) e **página 404** própria.

### Ciclo do currículo e da disciplina

```mermaid
stateDiagram-v2
    [*] --> EM_PREPARACAO: secretaria gera o currículo
    EM_PREPARACAO --> MATRICULAS_ABERTAS: abrir matrículas
    MATRICULAS_ABERTAS --> MATRICULAS_ENCERRADAS: encerrar matrículas

    state "Disciplina (Turma)" as turma {
        ABERTA --> LOTADA: 60 alunos
        LOTADA --> ABERTA: um aluno cancela
        ABERTA --> ATIVA: fim do período com 3+ alunos
        ABERTA --> CANCELADA: fim do período com menos de 3
    }
```

---

## Tecnologias Utilizadas

### Front-end
- React 19 + Vite
- React Router
- Axios
- Lucide React (ícones)
- Fontes Fraunces, IBM Plex Sans e IBM Plex Mono (Google Fonts)
- concurrently (sobe back e front juntos)
- CSS puro com variáveis (tema claro e escuro)

### Back-end
- Java 25
- Spring Boot 4.0.9 (Web MVC, Data MongoDB, Security, Validation)
- JJWT (token JWT)
- Lombok
- Apache Maven

### Infraestrutura & DevOps
- MongoDB Atlas (banco de dados)
- Docker (imagem do back-end e MongoDB local para desenvolvimento)
- Render (deploy do back-end) e Vercel (deploy do front-end)
- GitHub Actions (testes e build a cada push)

### APIs e serviços externos
- **MongoDB Atlas:** onde os dados ficam guardados.
- **Google Fonts:** carrega as fontes Fraunces, IBM Plex Sans e IBM Plex Mono no front.
- Nenhuma outra API externa é usada. O "sistema de cobranças" do enunciado é simulado dentro do próprio back-end (`CobrancaService`).

---

## Arquitetura

O back-end segue a arquitetura **MVC**:

- **Model:** documentos do MongoDB em `model`, com as regras que dependem só de um objeto (ex.: `Turma.fecharPeriodo()`).
- **View:** páginas React no front-end, que consomem a API REST.
- **Controller:** classes em `controller`, que recebem as requisições e chamam os `service`, onde ficam as regras que envolvem vários documentos.

A autenticação é *stateless*: no login o back-end devolve um token JWT, que o front-end envia no cabeçalho `Authorization` em todas as requisições. As permissões por perfil são feitas com `@PreAuthorize`.

### Diagramas (UML)

| Diagrama | Arquivo |
|---|---|
| Casos de Uso | [docs/casos-de-uso.md](docs/casos-de-uso.md) |
| Histórias de Usuário | [docs/historias-usuario.md](docs/historias-usuario.md) |
| Classes - v1 (inicial, com os *stubs*) | [docs/diagrama-classes-v1.md](docs/diagrama-classes-v1.md) |
| Classes - v2 (atualizado) | [docs/diagrama-classes-v2.md](docs/diagrama-classes-v2.md) |
| Pacotes (visão lógica) | [docs/diagrama-pacotes.md](docs/diagrama-pacotes.md) |

As mudanças entre a v1 e a v2 do diagrama de classes estão descritas no próprio arquivo da v2.

### Endpoints da API

| Método | Rota | Quem pode |
|---|---|---|
| GET | `/` e `/api/status` | público |
| POST | `/api/auth/login` | público |
| GET | `/api/auth/me` | logado |
| GET | `/api/cursos`, `/api/disciplinas` | logado |
| POST/PUT/DELETE | `/api/cursos`, `/api/disciplinas` | secretaria |
| GET/POST/DELETE | `/api/professores`, `/api/alunos` | secretaria |
| GET | `/api/curriculos`, `/api/curriculos/aberto`, `/api/curriculos/{id}/turmas` | logado |
| POST | `/api/curriculos` e `/api/curriculos/{id}/turmas` | secretaria |
| PATCH | `/api/curriculos/{id}/abrir` e `/api/curriculos/{id}/encerrar` | secretaria |
| DELETE | `/api/turmas/{id}` | secretaria |
| GET | `/api/turmas/minhas` | professor |
| GET | `/api/turmas/{id}/alunos` | professor (as suas) / secretaria |
| GET/POST | `/api/matriculas` | aluno |
| PATCH | `/api/matriculas/{id}/cancelar` | aluno |
| GET | `/api/cobrancas/minhas` | aluno |
| GET | `/api/cobrancas` | secretaria |

Exemplos prontos estão em [`Back/requests.http`](Back/requests.http).

---

## Instalação e Execução

### Pré-requisitos
- JDK 25
- Node.js 20+
- Um cluster no [MongoDB Atlas](https://www.mongodb.com/atlas) (o plano gratuito M0 serve) **ou** Docker para rodar um MongoDB local

### Variáveis de Ambiente

#### 1 Back-end (Spring Boot)

Copie o `Back/.env.example` para `Back/.env` e cole a *connection string* do Atlas (**Database > Connect > Drivers**):

```properties
MONGODB_URI=mongodb+srv://USUARIO:SENHA@SEU_CLUSTER.mongodb.net/?retryWrites=true&w=majority
MONGODB_DATABASE=matriculas
JWT_SECRET=uma-chave-com-pelo-menos-32-caracteres
CORS_ORIGINS=http://localhost:5173,https://*.vercel.app
```

Sem o `MONGODB_URI`, a API usa um MongoDB local em `mongodb://localhost:27018/matriculas`, que pode ser criado com:

```bash
docker run -d --name matriculas-mongo -p 27018:27017 mongo:8
```

O passo a passo do Atlas está no [README do Back](Back/README.md#-configurando-o-mongodb-atlas).

#### 2 Front-end (React, Vite)

Localmente não precisa de nada: o front usa `http://localhost:8080`. Na Vercel, cadastre `VITE_API_URL` com a URL do back no Render (ver `Front/.env.example`).

### Como Executar a Aplicação

#### Um terminal só (back + front) 

```bash
cd Front
npm install
npm run dev:all          # macOS / Linux
npm run dev:all:windows  # Windows
```

#### Ou em dois terminais

```bash
# Terminal 1: Back-end
cd Back
./mvnw spring-boot:run

# Terminal 2: Front-end
cd Front
npm install
npm run dev
```

### Endereços

| O quê | Endereço |
|---|---|
| Aplicação (abra no navegador) | **http://localhost:5173** |
| API | http://localhost:8080/api |
| Status da API e do banco | http://localhost:8080/api/status |

### Usuários de teste

Na primeira vez que a API sobe com o banco vazio, ela cria dados de exemplo (`config/DadosIniciais.java`). A senha de todos é **1234**.

| Usuário | Perfil | Observação |
|---|---|---|
| `secretaria` | Secretaria | |
| `ana.lima`, `carlos.souza`, `marina.rocha` | Professor | |
| `aluno1` | Aluno | Engenharia de Software, sem matrículas |
| `aluno2` a `aluno8` | Aluno | Engenharia de Software, já matriculados |
| `aluno9` | Aluno | Ciência da Computação |

Também são criados 2 cursos, 10 disciplinas e o currículo **2027/1** com as matrículas abertas.

---

## Onde ficam os dados

Os dados ficam no **MongoDB Atlas**, no banco `matriculas`, separados nestas coleções:

| Coleção | Conteúdo |
|---|---|
| `secretaria`, `professores`, `alunos` | Usuários (senha guardada com BCrypt) |
| `cursos`, `disciplinas` | Cadastros da secretaria |
| `curriculos` | Currículo de cada semestre e a situação do período de matrículas |
| `turmas` | Disciplinas oferecidas em cada currículo, com professor, inscritos e situação |
| `matriculas` | Matrícula do aluno em uma turma (obrigatória ou optativa, ativa ou cancelada) |
| `cobrancas` | O que foi enviado ao sistema de cobranças, por aluno e semestre |

As ligações entre documentos são feitas por id (`cursoId`, `turmaId`...). No front, o navegador só guarda o token do login e o tema escolhido (`localStorage`).

---

## Estrutura de Pastas

```
laboratorio03/
├── render.yaml               # blueprint do deploy no Render
├── docs/                     # diagramas UML e prints
│   └── prints/
├── Back/
│   ├── Dockerfile
│   ├── requests.http         # exemplos de requisições
│   ├── .env.example
│   ├── pom.xml
│   └── src/
│       ├── main/java/br/pucminas/matriculas/
│       │   ├── config/       # Security, CORS e dados iniciais
│       │   ├── controller/   # endpoints REST
│       │   ├── dto/          # entrada e saída da API
│       │   ├── exception/    # ErroResposta e GlobalExceptionHandler
│       │   ├── model/        # documentos do MongoDB
│       │   ├── repository/   # Spring Data MongoDB
│       │   ├── security/     # JWT
│       │   └── service/      # regras de negócio
│       └── test/             # testes de model, service e controller
└── Front/
    ├── vercel.json
    ├── .env.example
    └── src/
        ├── components/       # Menu, Modal, StatusBadge, BarraVagas...
        ├── config/           # apiConfig.js (URL da API)
        ├── context/          # AuthContext (login)
        ├── css/              # um css por componente ou tela
        ├── pages/            # telas
        ├── services/         # axios
        └── utils/
```

---

## Demonstração

**Login**

![Login](docs/prints/login.png)

**Secretaria - currículo do semestre com as matrículas abertas**

![Currículo](docs/prints/curriculo.png)

**Secretaria - período encerrado: disciplinas com menos de 3 alunos canceladas**

![Currículo encerrado](docs/prints/curriculo-encerrado.png)

**Secretaria - disciplinas, alunos e cobranças**

![Disciplinas](docs/prints/disciplinas.png)
![Alunos](docs/prints/alunos.png)
![Cobranças](docs/prints/cobrancas-secretaria.png)

**Aluno - matrícula e cobrança do semestre**

![Matrícula](docs/prints/matricula-aluno.png)
![Cobrança do aluno](docs/prints/cobrancas-aluno.png)

**Professor - alunos matriculados na disciplina**

![Turmas do professor](docs/prints/turmas-professor.png)

**Tema escuro**

![Tema escuro](docs/prints/matricula-escuro.png)

**Celular**

<p>
  <img src="docs/prints/celular-matricula.png" alt="Matrícula no celular" width="280"/>
  <img src="docs/prints/celular-curriculo.png" alt="Currículo no celular" width="280"/>
</p>

### Exemplo com cURL

```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"login":"aluno1","senha":"1234"}'
```

```json
{
  "token": "eyJhbGciOiJIUzM4NCJ9...",
  "usuario": { "id": "6b0cb084...", "nome": "Lucas Martins", "login": "aluno1", "perfil": "ALUNO", "matricula": "20251001", "cursoId": "6b0cb084..." }
}
```

---

## Testes

20 testes automatizados no back-end:

- **model:** limite de 60 alunos, reabertura de vaga ao cancelar, mínimo de 3 alunos no fim do período, ciclo do currículo e soma da cobrança;
- **service (Mockito):** matrícula, limite de 4 obrigatórias e 2 optativas, matrícula fora do período, de outro curso ou repetida, cancelamento e notificação da cobrança;
- **controller (MockMvc standalone):** códigos HTTP e formato do `ErroResposta`.

```bash
cd Back
./mvnw test
```

O workflow [`.github/workflows/laboratorio03.yml`](../.github/workflows/laboratorio03.yml) roda os testes do back e o lint + build do front a cada push.

---

## Documentações utilizadas

- [Spring Boot](https://docs.spring.io/spring-boot/index.html)
- [Spring Data MongoDB](https://docs.spring.io/spring-data/mongodb/reference/)
- [Spring Security](https://docs.spring.io/spring-security/reference/index.html)
- [MongoDB Atlas - Documentação](https://www.mongodb.com/docs/atlas/)
- [Render - Deploy com Docker](https://render.com/docs/docker)
- [Vercel - Vite](https://vercel.com/docs/frameworks/vite)
- [Projetos FullStack da disciplina](https://github.com/joaopauloaramuni/desenvolvimento-e-integracao-de-aplicacoes-web/tree/main/PROJETOS/FullStack)
- [React](https://react.dev/)
- [Vite](https://vite.dev/)
- [React Router](https://reactrouter.com/)
- [JJWT](https://github.com/jwtk/jjwt)
- [Mermaid](https://mermaid.js.org/)

---

## Autores

Trabalho individual.

| Nome | GitHub |
|---------|-----------------|
| Enzo Bambirra | <a href="https://github.com/Ennzzo">Ennzzo</a> |

---

## Agradecimentos

* [**Engenharia de Software PUC Minas**](https://www.instagram.com/engsoftwarepucminas/) - Pelo apoio institucional e estrutura acadêmica.
* [**Prof. Dr. João Paulo Aramuni**](https://github.com/joaopauloaramuni) - Pelo enunciado, materiais e template deste README.

---

## Licença

Este projeto é distribuído sob a **[Licença MIT](https://github.com/joaopauloaramuni/laboratorio-de-desenvolvimento-de-software/blob/main/LICENSE)**.
