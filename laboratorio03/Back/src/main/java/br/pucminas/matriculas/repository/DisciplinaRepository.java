package br.pucminas.matriculas.repository;

import br.pucminas.matriculas.model.Disciplina;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface DisciplinaRepository extends MongoRepository<Disciplina, String> {

    List<Disciplina> findByCursoIdOrderByCodigo(String cursoId);

    List<Disciplina> findAllByOrderByCodigo();

    boolean existsByCodigo(String codigo);

    boolean existsByCursoId(String cursoId);
}
