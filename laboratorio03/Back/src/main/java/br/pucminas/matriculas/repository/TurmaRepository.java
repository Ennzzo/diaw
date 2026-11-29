package br.pucminas.matriculas.repository;

import br.pucminas.matriculas.model.Turma;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface TurmaRepository extends MongoRepository<Turma, String> {

    List<Turma> findByCurriculoId(String curriculoId);

    List<Turma> findByProfessorId(String professorId);

    boolean existsByCurriculoIdAndDisciplinaId(String curriculoId, String disciplinaId);

    boolean existsByDisciplinaId(String disciplinaId);

    boolean existsByProfessorId(String professorId);
}
