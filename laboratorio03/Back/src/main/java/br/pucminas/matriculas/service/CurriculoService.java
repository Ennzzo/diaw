package br.pucminas.matriculas.service;

import br.pucminas.matriculas.dto.CurriculoRequest;
import br.pucminas.matriculas.exception.NaoEncontradoException;
import br.pucminas.matriculas.exception.RegraNegocioException;
import br.pucminas.matriculas.model.Curriculo;
import br.pucminas.matriculas.model.StatusCurriculo;
import br.pucminas.matriculas.repository.CurriculoRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class CurriculoService {

    private final CurriculoRepository curriculoRepository;

    public CurriculoService(CurriculoRepository curriculoRepository) {
        this.curriculoRepository = curriculoRepository;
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
}
