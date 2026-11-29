# Diagrama de Casos de Uso

```mermaid
flowchart LR
    secretaria((Secretaria))
    aluno((Aluno))
    professor((Professor))
    cobrancas((Sistema de<br/>Cobranças))

    subgraph Sistema de Matrículas
        uc1([Fazer login])
        uc2([Gerenciar cursos])
        uc3([Gerenciar disciplinas])
        uc4([Gerenciar professores])
        uc5([Gerenciar alunos])
        uc6([Gerar currículo do semestre])
        uc7([Abrir período de matrículas])
        uc8([Encerrar período de matrículas])
        uc9([Matricular-se em disciplina])
        uc10([Cancelar matrícula])
        uc11([Consultar matrículas])
        uc12([Consultar alunos da disciplina])
        uc13([Notificar cobrança])
        uc14([Consultar cobranças])
    end

    secretaria --- uc1
    secretaria --- uc2
    secretaria --- uc3
    secretaria --- uc4
    secretaria --- uc5
    secretaria --- uc6
    secretaria --- uc7
    secretaria --- uc8
    secretaria --- uc14

    aluno --- uc1
    aluno --- uc9
    aluno --- uc10
    aluno --- uc11
    aluno --- uc14

    professor --- uc1
    professor --- uc12

    uc9 -.->|include| uc13
    uc10 -.->|include| uc13
    uc13 --- cobrancas
```

## Descrição

| Caso de uso | Ator | Descrição |
|---|---|---|
| Fazer login | Secretaria, Aluno, Professor | Entra no sistema com usuário e senha |
| Gerenciar cursos | Secretaria | Cadastra cursos com nome e número de créditos |
| Gerenciar disciplinas | Secretaria | Cadastra as disciplinas que compõem cada curso |
| Gerenciar professores | Secretaria | Cadastra os professores e suas senhas |
| Gerenciar alunos | Secretaria | Cadastra os alunos, o curso de cada um e suas senhas |
| Gerar currículo do semestre | Secretaria | Cria o currículo do semestre e define quais disciplinas serão oferecidas e por qual professor |
| Abrir período de matrículas | Secretaria | Libera as matrículas do currículo para os alunos |
| Encerrar período de matrículas | Secretaria | Fecha o período: disciplinas com 3 ou mais alunos ficam ativas e as outras são canceladas |
| Matricular-se em disciplina | Aluno | Escolhe até 4 disciplinas obrigatórias (1ª opção) e 2 optativas, se houver vaga |
| Cancelar matrícula | Aluno | Cancela uma matrícula feita durante o período aberto |
| Consultar matrículas | Aluno | Vê as disciplinas em que está matriculado |
| Consultar alunos da disciplina | Professor | Vê a lista de alunos matriculados em cada disciplina que leciona |
| Notificar cobrança | Sistema de Cobranças | Recebe do sistema de matrículas as disciplinas do aluno no semestre para cobrar |
| Consultar cobranças | Aluno, Secretaria | Vê o valor cobrado por semestre |
