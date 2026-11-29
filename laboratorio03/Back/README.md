# Back-end - Sistema de Matrículas (Spring Boot + MongoDB Atlas) ☕

## 📖 Descrição

API REST do sistema de matrículas, feita com **Java 25**, **Spring Boot 4.0.9** e **Maven**, seguindo a arquitetura **MVC**. Os dados ficam no **MongoDB Atlas** e o acesso é protegido com **Spring Security + JWT**.

## 📦 Pacotes e responsabilidades

### ⚙️ config
`SecurityConfig` (rotas liberadas e `@EnableMethodSecurity`), `CorsConfig` + `CorsProperties` (quem pode chamar a API) e `DadosIniciais` (popula o banco vazio com usuários, cursos, disciplinas e o currículo 2027/1).

### 🔐 security
`JwtService` gera e valida o token. `JwtFilter` lê o cabeçalho `Authorization: Bearer ...`. `UsuarioDetailsService` carrega o usuário e o perfil (`SECRETARIA`, `PROFESSOR` ou `ALUNO`).

### 🎮 controller
`AuthController`, `CursoController`, `DisciplinaController`, `ProfessorController`, `AlunoController`, `CurriculoController`, `TurmaController`, `MatriculaController`, `CobrancaController` e `StatusController`.

### 🧠 service
Regras que envolvem vários documentos: limite de 4 obrigatórias e 2 optativas, matrícula só no curso do aluno e no período aberto, encerramento do período, notificação da cobrança e login único entre as três coleções de usuários.

### 🧩 model
`Usuario` (abstrata) com `Secretaria`, `Professor` e `Aluno`; `Curso`, `Disciplina`, `Curriculo`, `Turma`, `Matricula` e `Cobranca`. As regras de um objeto só ficam nele (ex.: `Turma.adicionarInscrito()` encerra as matrículas aos 60 alunos).

### 🗄️ repository
Interfaces do Spring Data MongoDB.

### 📨 dto
Objetos de entrada (`Request`) e saída (`Response`) da API.

### 🚨 exception
`GlobalExceptionHandler` transforma qualquer erro em um JSON padrão (`ErroResposta`):

```json
{
  "status": 400,
  "erro": "Bad Request",
  "mensagem": "Você já tem 4 disciplinas obrigatórias neste semestre",
  "caminho": "/api/matriculas",
  "timestamp": "2026-11-29T20:16:51"
}
```

## 🍃 Configurando o MongoDB Atlas

1. Crie uma conta em [mongodb.com/atlas](https://www.mongodb.com/atlas) e um cluster **M0 (gratuito)**.
2. Em **Database Access**, crie um usuário com senha (perfil *Read and write to any database*).
3. Em **Network Access**, clique em **Add IP Address** e libere `0.0.0.0/0` (necessário para o Render acessar).
4. Em **Database > Connect > Drivers**, copie a *connection string* e troque `<db_password>` pela senha do usuário.
5. Copie o `.env.example` para `.env` e cole a string em `MONGODB_URI`:

```properties
MONGODB_URI=mongodb+srv://USUARIO:SENHA@SEU_CLUSTER.mongodb.net/?retryWrites=true&w=majority
MONGODB_DATABASE=matriculas
```

As coleções são criadas sozinhas na primeira gravação, e os índices únicos (login, matrícula do aluno, código da disciplina e semestre) são criados quando a API sobe. O `.env` está no `.gitignore` e nunca deve ir para o GitHub.

Para desenvolver sem o Atlas, deixe o `MONGODB_URI` de fora e suba um MongoDB local:

```bash
docker run -d --name matriculas-mongo -p 27018:27017 mongo:8
```

## 🚀 Como rodar

```bash
./mvnw spring-boot:run        # macOS / Linux
mvnw.cmd spring-boot:run      # Windows
```

A API sobe em `http://localhost:8080`. Para conferir se ela e o banco estão no ar:

```bash
curl http://localhost:8080/api/status
# {"api":"online","banco":"online"}
```

Exemplos de todas as rotas estão em [`requests.http`](requests.http).

## 🧪 Testes

```bash
./mvnw test
```

Testes de model, service (Mockito) e controller (MockMvc em modo standalone, sem subir o Spring nem o banco).

## 🐳 Docker

```bash
docker build -t matriculas-api .
docker run -p 8080:8080 --env-file .env matriculas-api
```

## ☁️ Deploy no Render

1. No [Render](https://render.com), clique em **New > Blueprint**, escolha o repositório `diaw` e informe `laboratorio03/render.yaml` em **Blueprint Path**.
2. Preencha a variável `MONGODB_URI` com a string do Atlas. O `JWT_SECRET` é gerado pelo Render.
3. Depois do deploy, abra `https://SEU-SERVICO.onrender.com/api/status` e confira se aparece `"banco":"online"`.
