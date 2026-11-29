package br.pucminas.matriculas.repository;

import br.pucminas.matriculas.model.Cobranca;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

public interface CobrancaRepository extends MongoRepository<Cobranca, String> {

    Optional<Cobranca> findByAlunoIdAndCurriculoId(String alunoId, String curriculoId);

    List<Cobranca> findByAlunoIdOrderBySemestreDesc(String alunoId);

    List<Cobranca> findAllByOrderBySemestreDesc();
}
