package br.pucminas.matriculas.repository;

import br.pucminas.matriculas.model.Matricula;
import br.pucminas.matriculas.model.StatusMatricula;
import br.pucminas.matriculas.model.TipoMatricula;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface MatriculaRepository extends MongoRepository<Matricula, String> {

    List<Matricula> findByAlunoIdOrderByDataDesc(String alunoId);

    List<Matricula> findByTurmaIdAndStatus(String turmaId, StatusMatricula status);

    long countByAlunoIdAndCurriculoIdAndTipoAndStatus(String alunoId, String curriculoId, TipoMatricula tipo,
                                                      StatusMatricula status);

    boolean existsByAlunoIdAndTurmaIdAndStatus(String alunoId, String turmaId, StatusMatricula status);

    List<Matricula> findByAlunoIdAndCurriculoIdAndStatus(String alunoId, String curriculoId, StatusMatricula status);

    boolean existsByAlunoId(String alunoId);
}
