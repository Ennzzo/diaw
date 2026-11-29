package br.pucminas.matriculas.service;

import br.pucminas.matriculas.dto.AlunoMatriculadoResponse;
import br.pucminas.matriculas.dto.TurmaRequest;
import br.pucminas.matriculas.dto.TurmaResponse;
import br.pucminas.matriculas.exception.NaoEncontradoException;
import br.pucminas.matriculas.exception.RegraNegocioException;
import br.pucminas.matriculas.model.*;
import br.pucminas.matriculas.repository.*;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class TurmaService {

    private final TurmaRepository turmaRepository;
    private final DisciplinaRepository disciplinaRepository;
    private final ProfessorRepository professorRepository;
    private final MatriculaRepository matriculaRepository;
    private final AlunoRepository alunoRepository;
    private final CurriculoService curriculoService;

    public TurmaService(TurmaRepository turmaRepository, DisciplinaRepository disciplinaRepository,
                        ProfessorRepository professorRepository, MatriculaRepository matriculaRepository,
                        AlunoRepository alunoRepository, CurriculoService curriculoService) {
        this.turmaRepository = turmaRepository;
        this.matriculaRepository = matriculaRepository;
        this.alunoRepository = alunoRepository;
        this.disciplinaRepository = disciplinaRepository;
        this.professorRepository = professorRepository;
        this.curriculoService = curriculoService;
    }

    public Turma buscar(String id) {
        return turmaRepository.findById(id).orElseThrow(() -> new NaoEncontradoException("Turma não encontrada"));
    }

    public List<TurmaResponse> listarPorCurriculo(String curriculoId) {
        return montarResposta(turmaRepository.findByCurriculoId(curriculoId));
    }

    public List<TurmaResponse> listarDoProfessor(String login) {
        Professor professor = professorRepository.findByLogin(login)
                .orElseThrow(() -> new NaoEncontradoException("Professor não encontrado"));
        return montarResposta(turmaRepository.findByProfessorId(professor.getId()));
    }

    // o professor so ve as proprias turmas, a secretaria ve todas
    public List<AlunoMatriculadoResponse> listarAlunos(String turmaId, Usuario usuario) {
        Turma turma = buscar(turmaId);
        if (usuario.getPerfil() == Perfil.PROFESSOR && !turma.getProfessorId().equals(usuario.getId())) {
            throw new AccessDeniedException("Turma de outro professor");
        }

        List<Matricula> matriculas = matriculaRepository.findByTurmaIdAndStatus(turmaId, StatusMatricula.ATIVA);
        Map<String, Aluno> alunos = alunoRepository
                .findAllById(matriculas.stream().map(Matricula::getAlunoId).toList()).stream()
                .collect(Collectors.toMap(Aluno::getId, Function.identity()));

        return matriculas.stream()
                .map(m -> AlunoMatriculadoResponse.from(alunos.get(m.getAlunoId()), m))
                .sorted(Comparator.comparing(AlunoMatriculadoResponse::nome))
                .toList();
    }

    public TurmaResponse adicionar(String curriculoId, TurmaRequest dados) {
        Curriculo curriculo = curriculoService.buscar(curriculoId);
        if (!curriculo.podeEditar()) {
            throw new RegraNegocioException("O currículo só pode ser alterado antes de abrir as matrículas");
        }
        Disciplina disciplina = disciplinaRepository.findById(dados.disciplinaId())
                .orElseThrow(() -> new NaoEncontradoException("Disciplina não encontrada"));
        Professor professor = professorRepository.findById(dados.professorId())
                .orElseThrow(() -> new NaoEncontradoException("Professor não encontrado"));
        if (turmaRepository.existsByCurriculoIdAndDisciplinaId(curriculoId, disciplina.getId())) {
            throw new RegraNegocioException("A disciplina " + disciplina.getCodigo() + " já está neste currículo");
        }

        Turma turma = new Turma();
        turma.setCurriculoId(curriculoId);
        turma.setDisciplinaId(disciplina.getId());
        turma.setProfessorId(professor.getId());
        return TurmaResponse.from(turmaRepository.save(turma), disciplina, professor);
    }

    public void remover(String id) {
        Turma turma = buscar(id);
        if (!curriculoService.buscar(turma.getCurriculoId()).podeEditar()) {
            throw new RegraNegocioException("O currículo só pode ser alterado antes de abrir as matrículas");
        }
        turmaRepository.delete(turma);
    }

    // busca disciplinas e professores de uma vez so, em vez de um por turma
    public List<TurmaResponse> montarResposta(List<Turma> turmas) {
        Map<String, Disciplina> disciplinas = disciplinaRepository
                .findAllById(turmas.stream().map(Turma::getDisciplinaId).toList()).stream()
                .collect(Collectors.toMap(Disciplina::getId, Function.identity()));
        Map<String, Professor> professores = professorRepository
                .findAllById(turmas.stream().map(Turma::getProfessorId).toList()).stream()
                .collect(Collectors.toMap(Professor::getId, Function.identity()));

        return turmas.stream()
                .map(t -> TurmaResponse.from(t, disciplinas.get(t.getDisciplinaId()), professores.get(t.getProfessorId())))
                .sorted(Comparator.comparing(TurmaResponse::codigo))
                .toList();
    }
}
