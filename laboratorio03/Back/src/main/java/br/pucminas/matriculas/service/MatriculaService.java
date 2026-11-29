package br.pucminas.matriculas.service;

import br.pucminas.matriculas.dto.MatriculaRequest;
import br.pucminas.matriculas.dto.MatriculaResponse;
import br.pucminas.matriculas.dto.TurmaResponse;
import br.pucminas.matriculas.exception.NaoEncontradoException;
import br.pucminas.matriculas.exception.RegraNegocioException;
import br.pucminas.matriculas.model.*;
import br.pucminas.matriculas.repository.AlunoRepository;
import br.pucminas.matriculas.repository.DisciplinaRepository;
import br.pucminas.matriculas.repository.MatriculaRepository;
import br.pucminas.matriculas.repository.TurmaRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class MatriculaService {

    private final MatriculaRepository matriculaRepository;
    private final AlunoRepository alunoRepository;
    private final TurmaRepository turmaRepository;
    private final DisciplinaRepository disciplinaRepository;
    private final TurmaService turmaService;
    private final CurriculoService curriculoService;
    private final CobrancaService cobrancaService;

    public MatriculaService(MatriculaRepository matriculaRepository, AlunoRepository alunoRepository,
                            TurmaRepository turmaRepository, DisciplinaRepository disciplinaRepository,
                            TurmaService turmaService, CurriculoService curriculoService,
                            CobrancaService cobrancaService) {
        this.matriculaRepository = matriculaRepository;
        this.alunoRepository = alunoRepository;
        this.turmaRepository = turmaRepository;
        this.disciplinaRepository = disciplinaRepository;
        this.turmaService = turmaService;
        this.curriculoService = curriculoService;
        this.cobrancaService = cobrancaService;
    }

    public List<MatriculaResponse> listarDoAluno(String login) {
        Aluno aluno = buscarAluno(login);
        List<Matricula> matriculas = matriculaRepository.findByAlunoIdOrderByDataDesc(aluno.getId());

        List<Turma> turmas = turmaRepository.findAllById(matriculas.stream().map(Matricula::getTurmaId).toList());
        Map<String, TurmaResponse> turmasPorId = turmaService.montarResposta(turmas).stream()
                .collect(Collectors.toMap(TurmaResponse::id, Function.identity()));

        return matriculas.stream().map(m -> MatriculaResponse.from(m, turmasPorId.get(m.getTurmaId()))).toList();
    }

    public Matricula matricular(String login, MatriculaRequest dados) {
        Aluno aluno = buscarAluno(login);
        Turma turma = turmaService.buscar(dados.turmaId());
        Curriculo curriculo = curriculoService.buscar(turma.getCurriculoId());
        if (!curriculo.matriculasAbertas()) {
            throw new RegraNegocioException("O periodo de matriculas do semestre " + curriculo.getSemestre() + " nao esta aberto");
        }

        Disciplina disciplina = disciplinaRepository.findById(turma.getDisciplinaId())
                .orElseThrow(() -> new NaoEncontradoException("Disciplina nao encontrada"));
        if (!disciplina.getCursoId().equals(aluno.getCursoId())) {
            throw new RegraNegocioException("A disciplina " + disciplina.getCodigo() + " nao faz parte do seu curso");
        }
        if (matriculaRepository.existsByAlunoIdAndTurmaIdAndStatus(aluno.getId(), turma.getId(), StatusMatricula.ATIVA)) {
            throw new RegraNegocioException("Voce ja esta matriculado em " + disciplina.getNome());
        }

        long jaFeitas = matriculaRepository.countByAlunoIdAndCurriculoIdAndTipoAndStatus(aluno.getId(),
                curriculo.getId(), dados.tipo(), StatusMatricula.ATIVA);
        if (jaFeitas >= dados.tipo().getLimite()) {
            throw new RegraNegocioException("Voce ja tem " + dados.tipo().getLimite() + " disciplinas "
                    + (dados.tipo() == TipoMatricula.OBRIGATORIA ? "obrigatorias" : "optativas") + " neste semestre");
        }

        turma.adicionarInscrito();
        turmaRepository.save(turma);

        Matricula matricula = new Matricula();
        matricula.setAlunoId(aluno.getId());
        matricula.setTurmaId(turma.getId());
        matricula.setCurriculoId(curriculo.getId());
        matricula.setTipo(dados.tipo());
        matricula.setData(LocalDateTime.now());
        matriculaRepository.save(matricula);

        cobrancaService.notificar(aluno.getId(), curriculo);
        return matricula;
    }

    public Matricula cancelar(String login, String matriculaId) {
        Aluno aluno = buscarAluno(login);
        Matricula matricula = matriculaRepository.findById(matriculaId)
                .filter(m -> m.getAlunoId().equals(aluno.getId()))
                .orElseThrow(() -> new NaoEncontradoException("Matricula nao encontrada"));
        Curriculo curriculo = curriculoService.buscar(matricula.getCurriculoId());
        if (!curriculo.matriculasAbertas()) {
            throw new RegraNegocioException("So e possivel cancelar durante o periodo de matriculas");
        }

        matricula.cancelar();
        Turma turma = turmaService.buscar(matricula.getTurmaId());
        turma.removerInscrito();
        turmaRepository.save(turma);
        matriculaRepository.save(matricula);

        cobrancaService.notificar(aluno.getId(), curriculo);
        return matricula;
    }

    private Aluno buscarAluno(String login) {
        return alunoRepository.findByLogin(login).orElseThrow(() -> new NaoEncontradoException("Aluno nao encontrado"));
    }
}
