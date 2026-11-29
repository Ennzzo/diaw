package br.pucminas.matriculas.service;

import br.pucminas.matriculas.dto.MatriculaRequest;
import br.pucminas.matriculas.exception.RegraNegocioException;
import br.pucminas.matriculas.model.*;
import br.pucminas.matriculas.repository.AlunoRepository;
import br.pucminas.matriculas.repository.DisciplinaRepository;
import br.pucminas.matriculas.repository.MatriculaRepository;
import br.pucminas.matriculas.repository.TurmaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("MatriculaService")
class MatriculaServiceTest {

    @Mock
    private MatriculaRepository matriculaRepository;

    @Mock
    private AlunoRepository alunoRepository;

    @Mock
    private TurmaRepository turmaRepository;

    @Mock
    private DisciplinaRepository disciplinaRepository;

    @Mock
    private TurmaService turmaService;

    @Mock
    private CurriculoService curriculoService;

    @Mock
    private CobrancaService cobrancaService;

    @InjectMocks
    private MatriculaService matriculaService;

    private Aluno aluno;
    private Turma turma;
    private Curriculo curriculo;
    private Disciplina disciplina;

    @BeforeEach
    void setUp() {
        aluno = new Aluno();
        aluno.setId("a1");
        aluno.setLogin("aluno1");
        aluno.setCursoId("es");

        curriculo = new Curriculo();
        curriculo.setId("c1");
        curriculo.setSemestre("2027/1");
        curriculo.setStatus(StatusCurriculo.MATRICULAS_ABERTAS);

        disciplina = new Disciplina();
        disciplina.setId("d1");
        disciplina.setCodigo("ES203");
        disciplina.setNome("DIAW");
        disciplina.setCursoId("es");

        turma = new Turma();
        turma.setId("t1");
        turma.setCurriculoId("c1");
        turma.setDisciplinaId("d1");
    }

    private void prepararMatricula() {
        when(alunoRepository.findByLogin("aluno1")).thenReturn(Optional.of(aluno));
        when(turmaService.buscar("t1")).thenReturn(turma);
        when(curriculoService.buscar("c1")).thenReturn(curriculo);
        when(disciplinaRepository.findById("d1")).thenReturn(Optional.of(disciplina));
    }

    @Test
    @DisplayName("matricula o aluno, ocupa uma vaga e notifica a cobranca")
    void matricula() {
        prepararMatricula();
        when(matriculaRepository.countByAlunoIdAndCurriculoIdAndTipoAndStatus("a1", "c1", TipoMatricula.OBRIGATORIA,
                StatusMatricula.ATIVA)).thenReturn(3L);

        Matricula matricula = matriculaService.matricular("aluno1", new MatriculaRequest("t1", TipoMatricula.OBRIGATORIA));

        assertEquals(StatusMatricula.ATIVA, matricula.getStatus());
        assertEquals(1, turma.getTotalInscritos());
        verify(matriculaRepository).save(any(Matricula.class));
        verify(cobrancaService).notificar("a1", curriculo);
    }

    @Test
    @DisplayName("nao deixa passar de 4 obrigatorias")
    void limiteObrigatorias() {
        prepararMatricula();
        when(matriculaRepository.countByAlunoIdAndCurriculoIdAndTipoAndStatus("a1", "c1", TipoMatricula.OBRIGATORIA,
                StatusMatricula.ATIVA)).thenReturn(4L);

        var erro = assertThrows(RegraNegocioException.class,
                () -> matriculaService.matricular("aluno1", new MatriculaRequest("t1", TipoMatricula.OBRIGATORIA)));

        assertTrue(erro.getMessage().contains("4 disciplinas obrigatorias"));
        verify(matriculaRepository, never()).save(any());
    }

    @Test
    @DisplayName("nao deixa passar de 2 optativas")
    void limiteOptativas() {
        prepararMatricula();
        when(matriculaRepository.countByAlunoIdAndCurriculoIdAndTipoAndStatus("a1", "c1", TipoMatricula.OPTATIVA,
                StatusMatricula.ATIVA)).thenReturn(2L);

        assertThrows(RegraNegocioException.class,
                () -> matriculaService.matricular("aluno1", new MatriculaRequest("t1", TipoMatricula.OPTATIVA)));
    }

    @Test
    @DisplayName("nao matricula fora do periodo de matriculas")
    void foraDoPeriodo() {
        curriculo.setStatus(StatusCurriculo.EM_PREPARACAO);
        when(alunoRepository.findByLogin("aluno1")).thenReturn(Optional.of(aluno));
        when(turmaService.buscar("t1")).thenReturn(turma);
        when(curriculoService.buscar("c1")).thenReturn(curriculo);

        assertThrows(RegraNegocioException.class,
                () -> matriculaService.matricular("aluno1", new MatriculaRequest("t1", TipoMatricula.OBRIGATORIA)));
    }

    @Test
    @DisplayName("nao matricula em disciplina de outro curso")
    void outroCurso() {
        disciplina.setCursoId("cc");
        prepararMatricula();

        assertThrows(RegraNegocioException.class,
                () -> matriculaService.matricular("aluno1", new MatriculaRequest("t1", TipoMatricula.OBRIGATORIA)));
    }

    @Test
    @DisplayName("nao matricula duas vezes na mesma disciplina")
    void duplicada() {
        prepararMatricula();
        when(matriculaRepository.existsByAlunoIdAndTurmaIdAndStatus("a1", "t1", StatusMatricula.ATIVA)).thenReturn(true);

        assertThrows(RegraNegocioException.class,
                () -> matriculaService.matricular("aluno1", new MatriculaRequest("t1", TipoMatricula.OPTATIVA)));
    }

    @Test
    @DisplayName("ao cancelar libera a vaga e recalcula a cobranca")
    void cancela() {
        Matricula matricula = new Matricula();
        matricula.setId("m1");
        matricula.setAlunoId("a1");
        matricula.setTurmaId("t1");
        matricula.setCurriculoId("c1");
        turma.setTotalInscritos(5);
        when(alunoRepository.findByLogin("aluno1")).thenReturn(Optional.of(aluno));
        when(matriculaRepository.findById("m1")).thenReturn(Optional.of(matricula));
        when(curriculoService.buscar("c1")).thenReturn(curriculo);
        when(turmaService.buscar("t1")).thenReturn(turma);

        matriculaService.cancelar("aluno1", "m1");

        assertEquals(StatusMatricula.CANCELADA, matricula.getStatus());
        assertEquals(4, turma.getTotalInscritos());
        verify(cobrancaService).notificar("a1", curriculo);
    }
}
