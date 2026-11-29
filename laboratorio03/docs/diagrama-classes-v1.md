# Diagrama de Classes - v1

Primeira versão, feita a partir do enunciado. As classes do pacote `model` do back-end foram criadas com estes atributos e com os métodos em *stub*.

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

    Usuario --> Perfil
    Curriculo --> StatusCurriculo
    Turma --> StatusTurma
    Matricula --> TipoMatricula
    Matricula --> StatusMatricula
```

## Decisões

- **Turma:** o enunciado fala que a secretaria "gera o currículo para cada semestre". A disciplina é fixa do curso, mas a oferta dela muda a cada semestre (professor, alunos inscritos e situação). Por isso a oferta virou a classe `Turma`, ligada ao `Curriculo`.
- **Usuários:** `Secretaria`, `Professor` e `Aluno` herdam de `Usuario`, que guarda login e senha.
- **MongoDB:** as ligações entre documentos são feitas por id (`cursoId`, `turmaId`...), e não por objetos aninhados.
- **Cobrança:** o sistema de cobranças é externo ao de matrículas. Aqui ele é representado pela classe `Cobranca`, que recebe as disciplinas do aluno no semestre.
