package br.pucminas.matriculas.config;

import br.pucminas.matriculas.dto.*;
import br.pucminas.matriculas.model.*;
import br.pucminas.matriculas.repository.SecretariaRepository;
import br.pucminas.matriculas.service.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

// popula o banco na primeira vez que a API sobe (quando ainda nao tem a secretaria)
@Component
public class DadosIniciais implements CommandLineRunner {

    private final SecretariaRepository secretariaRepository;
    private final PasswordEncoder passwordEncoder;
    private final CursoService cursoService;
    private final DisciplinaService disciplinaService;
    private final ProfessorService professorService;
    private final AlunoService alunoService;
    private final CurriculoService curriculoService;
    private final TurmaService turmaService;
    private final MatriculaService matriculaService;

    public DadosIniciais(SecretariaRepository secretariaRepository, PasswordEncoder passwordEncoder,
                         CursoService cursoService, DisciplinaService disciplinaService,
                         ProfessorService professorService, AlunoService alunoService,
                         CurriculoService curriculoService, TurmaService turmaService,
                         MatriculaService matriculaService) {
        this.secretariaRepository = secretariaRepository;
        this.passwordEncoder = passwordEncoder;
        this.cursoService = cursoService;
        this.disciplinaService = disciplinaService;
        this.professorService = professorService;
        this.alunoService = alunoService;
        this.curriculoService = curriculoService;
        this.turmaService = turmaService;
        this.matriculaService = matriculaService;
    }

    @Override
    public void run(String... args) {
        if (secretariaRepository.count() > 0) {
            return;
        }

        Secretaria secretaria = new Secretaria();
        secretaria.setNome("Secretaria Academica");
        secretaria.setLogin("secretaria");
        secretaria.setSenha(passwordEncoder.encode("1234"));
        secretariaRepository.save(secretaria);

        Curso software = cursoService.criar(new CursoRequest("Engenharia de Software", 240));
        Curso computacao = cursoService.criar(new CursoRequest("Ciencia da Computacao", 220));

        List<Disciplina> disciplinas = new ArrayList<>();
        disciplinas.add(disciplinaService.criar(new DisciplinaRequest("ES201", "Programacao Modular", 4, software.getId())));
        disciplinas.add(disciplinaService.criar(new DisciplinaRequest("ES202", "Banco de Dados", 4, software.getId())));
        disciplinas.add(disciplinaService.criar(new DisciplinaRequest("ES203", "Desenvolvimento de Aplicacoes Web", 4, software.getId())));
        disciplinas.add(disciplinaService.criar(new DisciplinaRequest("ES204", "Engenharia de Requisitos", 4, software.getId())));
        disciplinas.add(disciplinaService.criar(new DisciplinaRequest("ES205", "Arquitetura de Software", 4, software.getId())));
        disciplinas.add(disciplinaService.criar(new DisciplinaRequest("ES206", "Interacao Humano-Computador", 2, software.getId())));
        disciplinas.add(disciplinaService.criar(new DisciplinaRequest("ES207", "Gestao de Projetos", 2, software.getId())));
        disciplinas.add(disciplinaService.criar(new DisciplinaRequest("ES208", "Computacao em Nuvem", 2, software.getId())));
        disciplinas.add(disciplinaService.criar(new DisciplinaRequest("CC201", "Estruturas de Dados", 4, computacao.getId())));
        disciplinas.add(disciplinaService.criar(new DisciplinaRequest("CC202", "Teoria da Computacao", 4, computacao.getId())));

        List<Professor> professores = List.of(
                professorService.criar(new ProfessorRequest("Ana Lima", "ana.lima", "1234")),
                professorService.criar(new ProfessorRequest("Carlos Souza", "carlos.souza", "1234")),
                professorService.criar(new ProfessorRequest("Marina Rocha", "marina.rocha", "1234")));

        String[] nomes = {"Lucas Martins", "Beatriz Alves", "Rafael Costa", "Julia Ferreira", "Pedro Henrique Dias",
                "Camila Ribeiro", "Gabriel Nunes", "Larissa Teixeira"};
        for (int i = 0; i < nomes.length; i++) {
            alunoService.criar(new AlunoRequest(nomes[i], "aluno" + (i + 1), "1234", "2025" + (1001 + i), software.getId()));
        }
        alunoService.criar(new AlunoRequest("Thiago Moreira", "aluno9", "1234", "20251009", computacao.getId()));

        Curriculo curriculo = curriculoService.gerar(new CurriculoRequest("2027/1"));
        List<TurmaResponse> turmas = new ArrayList<>();
        for (int i = 0; i < disciplinas.size(); i++) {
            Professor professor = professores.get(i % professores.size());
            turmas.add(turmaService.adicionar(curriculo.getId(), new TurmaRequest(disciplinas.get(i).getId(), professor.getId())));
        }
        curriculoService.abrirMatriculas(curriculo.getId());

        // o aluno1 fica sem matriculas para mostrar a tela vazia
        matricular("aluno2", turmas, TipoMatricula.OBRIGATORIA, 0, 1, 2, 3);
        matricular("aluno2", turmas, TipoMatricula.OPTATIVA, 5);
        matricular("aluno3", turmas, TipoMatricula.OBRIGATORIA, 0, 1, 2, 4);
        matricular("aluno4", turmas, TipoMatricula.OBRIGATORIA, 0, 2, 4);
        matricular("aluno4", turmas, TipoMatricula.OPTATIVA, 6, 7);
        matricular("aluno5", turmas, TipoMatricula.OBRIGATORIA, 1, 2, 3);
        matricular("aluno6", turmas, TipoMatricula.OBRIGATORIA, 0, 2);
        matricular("aluno7", turmas, TipoMatricula.OBRIGATORIA, 2, 4);
        matricular("aluno8", turmas, TipoMatricula.OPTATIVA, 5);
    }

    private void matricular(String login, List<TurmaResponse> turmas, TipoMatricula tipo, int... posicoes) {
        for (int posicao : posicoes) {
            matriculaService.matricular(login, new MatriculaRequest(turmas.get(posicao).id(), tipo));
        }
    }
}
