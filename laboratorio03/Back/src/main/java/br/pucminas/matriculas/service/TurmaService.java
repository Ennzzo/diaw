package br.pucminas.matriculas.service;

import br.pucminas.matriculas.dto.TurmaRequest;
import br.pucminas.matriculas.dto.TurmaResponse;
import br.pucminas.matriculas.exception.NaoEncontradoException;
import br.pucminas.matriculas.exception.RegraNegocioException;
import br.pucminas.matriculas.model.Curriculo;
import br.pucminas.matriculas.model.Disciplina;
import br.pucminas.matriculas.model.Professor;
import br.pucminas.matriculas.model.Turma;
import br.pucminas.matriculas.repository.DisciplinaRepository;
import br.pucminas.matriculas.repository.ProfessorRepository;
import br.pucminas.matriculas.repository.TurmaRepository;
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
    private final CurriculoService curriculoService;

    public TurmaService(TurmaRepository turmaRepository, DisciplinaRepository disciplinaRepository,
                        ProfessorRepository professorRepository, CurriculoService curriculoService) {
        this.turmaRepository = turmaRepository;
        this.disciplinaRepository = disciplinaRepository;
        this.professorRepository = professorRepository;
        this.curriculoService = curriculoService;
    }

    public Turma buscar(String id) {
        return turmaRepository.findById(id).orElseThrow(() -> new NaoEncontradoException("Turma nao encontrada"));
    }

    public List<TurmaResponse> listarPorCurriculo(String curriculoId) {
        return montarResposta(turmaRepository.findByCurriculoId(curriculoId));
    }

    public TurmaResponse adicionar(String curriculoId, TurmaRequest dados) {
        Curriculo curriculo = curriculoService.buscar(curriculoId);
        if (!curriculo.podeEditar()) {
            throw new RegraNegocioException("O curriculo so pode ser alterado antes de abrir as matriculas");
        }
        Disciplina disciplina = disciplinaRepository.findById(dados.disciplinaId())
                .orElseThrow(() -> new NaoEncontradoException("Disciplina nao encontrada"));
        Professor professor = professorRepository.findById(dados.professorId())
                .orElseThrow(() -> new NaoEncontradoException("Professor nao encontrado"));
        if (turmaRepository.existsByCurriculoIdAndDisciplinaId(curriculoId, disciplina.getId())) {
            throw new RegraNegocioException("A disciplina " + disciplina.getCodigo() + " ja esta neste curriculo");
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
            throw new RegraNegocioException("O curriculo so pode ser alterado antes de abrir as matriculas");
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
