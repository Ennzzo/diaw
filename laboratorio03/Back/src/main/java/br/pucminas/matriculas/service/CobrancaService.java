package br.pucminas.matriculas.service;

import br.pucminas.matriculas.dto.CobrancaResponse;
import br.pucminas.matriculas.model.*;
import br.pucminas.matriculas.repository.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

// faz o papel do sistema de cobrancas: recebe as disciplinas do aluno no semestre e calcula o valor
@Service
public class CobrancaService {

    private final CobrancaRepository cobrancaRepository;
    private final MatriculaRepository matriculaRepository;
    private final TurmaRepository turmaRepository;
    private final DisciplinaRepository disciplinaRepository;
    private final AlunoRepository alunoRepository;
    private final double valorCredito;

    public CobrancaService(CobrancaRepository cobrancaRepository, MatriculaRepository matriculaRepository,
                           TurmaRepository turmaRepository, DisciplinaRepository disciplinaRepository,
                           AlunoRepository alunoRepository, @Value("${app.cobranca.valor-credito}") double valorCredito) {
        this.cobrancaRepository = cobrancaRepository;
        this.matriculaRepository = matriculaRepository;
        this.turmaRepository = turmaRepository;
        this.disciplinaRepository = disciplinaRepository;
        this.alunoRepository = alunoRepository;
        this.valorCredito = valorCredito;
    }

    public void notificar(String alunoId, Curriculo curriculo) {
        List<Matricula> matriculas = matriculaRepository.findByAlunoIdAndCurriculoIdAndStatus(alunoId,
                curriculo.getId(), StatusMatricula.ATIVA);
        Cobranca cobranca = cobrancaRepository.findByAlunoIdAndCurriculoId(alunoId, curriculo.getId())
                .orElseGet(Cobranca::new);

        if (matriculas.isEmpty()) {
            if (cobranca.getId() != null) {
                cobrancaRepository.delete(cobranca);
            }
            return;
        }

        List<Turma> turmas = turmaRepository.findAllById(matriculas.stream().map(Matricula::getTurmaId).toList());
        Map<String, Disciplina> disciplinas = disciplinaRepository
                .findAllById(turmas.stream().map(Turma::getDisciplinaId).toList()).stream()
                .collect(Collectors.toMap(Disciplina::getId, Function.identity()));

        List<ItemCobranca> itens = new ArrayList<>();
        for (Turma turma : turmas) {
            Disciplina disciplina = disciplinas.get(turma.getDisciplinaId());
            itens.add(new ItemCobranca(disciplina.getCodigo() + " - " + disciplina.getNome(), disciplina.getCreditos(),
                    disciplina.getCreditos() * valorCredito));
        }

        cobranca.setAlunoId(alunoId);
        cobranca.setCurriculoId(curriculo.getId());
        cobranca.setSemestre(curriculo.getSemestre());
        cobranca.setItens(itens);
        cobranca.calcularTotal();
        cobranca.setAtualizadoEm(LocalDateTime.now());
        cobrancaRepository.save(cobranca);
    }

    public List<CobrancaResponse> listarDoAluno(String login) {
        Aluno aluno = alunoRepository.findByLogin(login).orElseThrow();
        return cobrancaRepository.findByAlunoIdOrderBySemestreDesc(aluno.getId()).stream()
                .map(c -> CobrancaResponse.from(c, aluno))
                .toList();
    }

    public List<CobrancaResponse> listarTodas() {
        List<Cobranca> cobrancas = cobrancaRepository.findAllByOrderBySemestreDesc();
        Map<String, Aluno> alunos = alunoRepository
                .findAllById(cobrancas.stream().map(Cobranca::getAlunoId).toList()).stream()
                .collect(Collectors.toMap(Aluno::getId, Function.identity()));
        return cobrancas.stream().map(c -> CobrancaResponse.from(c, alunos.get(c.getAlunoId()))).toList();
    }
}
