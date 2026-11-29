package br.pucminas.matriculas.service;

import br.pucminas.matriculas.dto.CurriculoRequest;
import br.pucminas.matriculas.exception.NaoEncontradoException;
import br.pucminas.matriculas.exception.RegraNegocioException;
import br.pucminas.matriculas.model.*;
import br.pucminas.matriculas.repository.CurriculoRepository;
import br.pucminas.matriculas.repository.MatriculaRepository;
import br.pucminas.matriculas.repository.TurmaRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class CurriculoService {

    private final CurriculoRepository curriculoRepository;
    private final TurmaRepository turmaRepository;
    private final MatriculaRepository matriculaRepository;

    public CurriculoService(CurriculoRepository curriculoRepository, TurmaRepository turmaRepository,
                            MatriculaRepository matriculaRepository) {
        this.curriculoRepository = curriculoRepository;
        this.turmaRepository = turmaRepository;
        this.matriculaRepository = matriculaRepository;
    }

    public List<Curriculo> listar() {
        return curriculoRepository.findAllByOrderBySemestreDesc();
    }

    public Curriculo buscar(String id) {
        return curriculoRepository.findById(id)
                .orElseThrow(() -> new NaoEncontradoException("Curriculo nao encontrado"));
    }

    public Curriculo buscarAberto() {
        return curriculoRepository.findFirstByStatus(StatusCurriculo.MATRICULAS_ABERTAS)
                .orElseThrow(() -> new NaoEncontradoException("Nenhum periodo de matriculas aberto"));
    }

    public Curriculo gerar(CurriculoRequest dados) {
        if (curriculoRepository.existsBySemestre(dados.semestre())) {
            throw new RegraNegocioException("Ja existe um curriculo para o semestre " + dados.semestre());
        }
        Curriculo curriculo = new Curriculo();
        curriculo.setSemestre(dados.semestre());
        curriculo.setCriadoEm(LocalDateTime.now());
        return curriculoRepository.save(curriculo);
    }

    public Curriculo abrirMatriculas(String id) {
        Curriculo curriculo = buscar(id);
        if (curriculoRepository.findFirstByStatus(StatusCurriculo.MATRICULAS_ABERTAS).isPresent()) {
            throw new RegraNegocioException("Ja existe um periodo de matriculas aberto. Encerre-o antes de abrir outro");
        }
        curriculo.abrirMatriculas();
        return curriculoRepository.save(curriculo);
    }

    public Curriculo encerrarMatriculas(String id) {
        Curriculo curriculo = buscar(id);
        curriculo.encerrarMatriculas();

        for (Turma turma : turmaRepository.findByCurriculoId(id)) {
            turma.fecharPeriodo();
            turmaRepository.save(turma);

            if (turma.getStatus() == StatusTurma.CANCELADA) {
                List<Matricula> matriculas = matriculaRepository.findByTurmaIdAndStatus(turma.getId(), StatusMatricula.ATIVA);
                matriculas.forEach(Matricula::cancelar);
                matriculaRepository.saveAll(matriculas);
            }
        }
        return curriculoRepository.save(curriculo);
    }
}
