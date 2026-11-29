package br.pucminas.matriculas.repository;

import br.pucminas.matriculas.model.Curriculo;
import br.pucminas.matriculas.model.StatusCurriculo;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

public interface CurriculoRepository extends MongoRepository<Curriculo, String> {

    List<Curriculo> findAllByOrderBySemestreDesc();

    Optional<Curriculo> findFirstByStatus(StatusCurriculo status);

    boolean existsBySemestre(String semestre);
}
