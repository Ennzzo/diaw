# Histórias de Usuário

**HU01 - Login**
Como usuário (aluno, professor ou secretaria), quero entrar com usuário e senha para acessar o sistema.
- Critério: sem login nenhuma tela além da de login pode ser acessada.
- Critério: cada perfil só vê as telas e as ações que são dele.

**HU02 - Gerenciar cursos**
Como secretaria, quero cadastrar cursos com nome e número de créditos para organizar as disciplinas.
- Critério: um curso com disciplinas ou alunos não pode ser excluído.

**HU03 - Gerenciar disciplinas**
Como secretaria, quero cadastrar disciplinas (código, nome e créditos) ligadas a um curso.
- Critério: o código da disciplina não pode repetir.

**HU04 - Gerenciar professores e alunos**
Como secretaria, quero cadastrar professores e alunos com login e senha para que eles possam usar o sistema.
- Critério: o login não pode repetir entre nenhum usuário.
- Critério: a senha é guardada criptografada.

**HU05 - Gerar currículo do semestre**
Como secretaria, quero gerar o currículo de cada semestre escolhendo as disciplinas oferecidas e o professor de cada uma.
- Critério: só é possível alterar as disciplinas do currículo antes de abrir as matrículas.

**HU06 - Período de matrículas**
Como secretaria, quero abrir e encerrar o período de matrículas do semestre.
- Critério: só um currículo pode estar com matrículas abertas por vez.
- Critério: ao encerrar, a disciplina com pelo menos 3 alunos fica ativa e a que tiver menos é cancelada.

**HU07 - Matricular-se**
Como aluno, quero me matricular nas disciplinas do meu curso durante o período de matrículas.
- Critério: no máximo 4 disciplinas como 1ª opção (obrigatórias) e 2 optativas.
- Critério: cada disciplina aceita no máximo 60 alunos; ao chegar a 60, as matrículas nela são encerradas.
- Critério: não é possível se matricular duas vezes na mesma disciplina.

**HU08 - Cancelar matrícula**
Como aluno, quero cancelar uma matrícula feita anteriormente enquanto o período estiver aberto.
- Critério: ao cancelar, a vaga volta a ficar disponível.

**HU09 - Cobrança**
Como aluno, quero ver o valor que será cobrado pelas disciplinas do semestre.
- Critério: a cada matrícula ou cancelamento, o sistema de cobranças é notificado e recalcula o valor.
- Critério: disciplinas canceladas no fim do período não são cobradas.

**HU10 - Alunos da disciplina**
Como professor, quero ver os alunos matriculados em cada disciplina que leciono.
