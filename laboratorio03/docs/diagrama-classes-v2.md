# Diagrama de Classes - v2

Versão atualizada depois da implementação do protótipo. As classes do `model` são as mesmas da v1, agora com os métodos implementados, e o diagrama passou a mostrar também os *services*, onde ficam as regras que envolvem mais de um documento do MongoDB.

```mermaid
classDiagram
    class Usuario {
        <<abstract>>
        -String id
        -String nome
        -String login
        -String senha
        +getPerfil() Perfil
    }

    class Secretaria
    class Professor

    class Aluno {
        -String matricula
        -String cursoId
    }

    class Curso {
        -String id
        -String nome
        -int creditos
    }

    class Disciplina {
        -String id
        -String codigo
        -String nome
        -int creditos
        -String cursoId
    }

    class Curriculo {
        -String id
        -String semestre
        -StatusCurriculo status
        -LocalDateTime criadoEm
        +abrirMatriculas()
        +encerrarMatriculas()
        +matriculasAbertas() boolean
        +podeEditar() boolean
    }

    class Turma {
        +int MAXIMO_ALUNOS = 60
        +int MINIMO_ALUNOS = 3
        -String id
        -String curriculoId
        -String disciplinaId
        -String professorId
        -int totalInscritos
        -StatusTurma status
        +temVaga() boolean
        +adicionarInscrito()
        +removerInscrito()
        +fecharPeriodo()
    }

    class Matricula {
        -String id
        -String alunoId
        -String turmaId
        -String curriculoId
        -TipoMatricula tipo
        -StatusMatricula status
        -LocalDateTime data
        +ativa() boolean
        +cancelar()
    }

    class Cobranca {
        -String id
        -String alunoId
        -String curriculoId
        -String semestre
        -List~ItemCobranca~ itens
        -double valorTotal
        -LocalDateTime atualizadoEm
        +calcularTotal()
    }

    class ItemCobranca {
        <<record>>
        String disciplina
        int creditos
        double valor
    }

    class Perfil {
        <<enumeration>>
        SECRETARIA
        PROFESSOR
        ALUNO
    }

    class StatusCurriculo {
        <<enumeration>>
        EM_PREPARACAO
        MATRICULAS_ABERTAS
        MATRICULAS_ENCERRADAS
    }

    class StatusTurma {
        <<enumeration>>
        ABERTA
        LOTADA
        ATIVA
        CANCELADA
    }

    class TipoMatricula {
        <<enumeration>>
        OBRIGATORIA (limite 4)
        OPTATIVA (limite 2)
        +getLimite() int
    }

    class StatusMatricula {
        <<enumeration>>
        ATIVA
        CANCELADA
    }

    Usuario <|-- Secretaria
    Usuario <|-- Professor
    Usuario <|-- Aluno

    Curso "1" *-- "*" Disciplina : é constituído por
    Aluno "*" --> "1" Curso : cursa
    Curriculo "1" *-- "*" Turma : oferece
    Turma "*" --> "1" Disciplina
    Turma "*" --> "1" Professor : leciona
    Aluno "1" --> "*" Matricula
    Matricula "*" --> "1" Turma
    Aluno "1" --> "*" Cobranca
    Cobranca "1" *-- "*" ItemCobranca
    Cobranca "*" --> "1" Curriculo

    class UsuarioService {
        +buscarPorLogin(login) Optional~Usuario~
        +validarLoginLivre(login)
    }

    class CurriculoService {
        +gerar(semestre) Curriculo
        +abrirMatriculas(id) Curriculo
        +encerrarMatriculas(id) Curriculo
        +buscarAberto() Curriculo
    }

    class TurmaService {
        +adicionar(curriculoId, disciplinaId, professorId) Turma
        +remover(id)
        +listarDoProfessor(login) List~Turma~
        +listarAlunos(turmaId, usuario) List~Aluno~
    }

    class MatriculaService {
        +matricular(login, turmaId, tipo) Matricula
        +cancelar(login, matriculaId) Matricula
        +listarDoAluno(login) List~Matricula~
    }

    class CobrancaService {
        <<sistema de cobranças>>
        -double valorCredito
        +notificar(alunoId, curriculo)
        +listarDoAluno(login) List~Cobranca~
        +listarTodas() List~Cobranca~
    }

    MatriculaService ..> Turma : adicionarInscrito / removerInscrito
    MatriculaService ..> Matricula : cria / cancelar
    MatriculaService ..> CobrancaService : notifica
    CurriculoService ..> Curriculo : abrir / encerrar
    CurriculoService ..> Turma : fecharPeriodo
    CurriculoService ..> CobrancaService : notifica
    TurmaService ..> Turma
    CobrancaService ..> Cobranca : recalcula
    UsuarioService ..> Usuario

    Usuario --> Perfil
    Curriculo --> StatusCurriculo
    Turma --> StatusTurma
    Matricula --> TipoMatricula
    Matricula --> StatusMatricula
```

## Mudanças em relação à v1

- Entraram no diagrama as classes de **serviço**. As regras que só dependem de um objeto ficaram no próprio modelo (`Turma.adicionarInscrito()`, `Turma.fecharPeriodo()`, `Curriculo.abrirMatriculas()`...), mas o limite de 4 obrigatórias e 2 optativas depende das outras matrículas do aluno, então ficou no `MatriculaService`.
- `TipoMatricula` passou a guardar o **limite** de cada tipo (`getLimite()`), em vez de deixar os números 4 e 2 soltos no código.
- O **sistema de cobranças** virou o `CobrancaService`. A cada matrícula ou cancelamento ele é notificado e **recalcula** a cobrança do aluno no semestre (valor por crédito × créditos de cada disciplina). Se o aluno fica sem matrículas, a cobrança é apagada.
- No **encerramento do período**, além de cancelar a turma com menos de 3 alunos, as matrículas dessa turma também são canceladas e a cobrança dos alunos afetados é recalculada, para que disciplina cancelada não seja cobrada.
- Como cada perfil fica numa coleção diferente do MongoDB (`secretaria`, `professores`, `alunos`), o login passou pelo `UsuarioService`, que procura nas três coleções e garante que o login não se repete entre elas.
- O professor só consegue ver os alunos das próprias turmas (`TurmaService.listarAlunos` recebe o usuário logado); a secretaria vê de todas.
