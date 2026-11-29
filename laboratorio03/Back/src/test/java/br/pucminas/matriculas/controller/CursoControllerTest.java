package br.pucminas.matriculas.controller;

import br.pucminas.matriculas.dto.CursoRequest;
import br.pucminas.matriculas.exception.GlobalExceptionHandler;
import br.pucminas.matriculas.exception.RegraNegocioException;
import br.pucminas.matriculas.model.Curso;
import br.pucminas.matriculas.service.CursoService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;

import static org.hamcrest.Matchers.hasSize;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

// testa os endpoints sem subir o Spring nem o banco
@ExtendWith(MockitoExtension.class)
@DisplayName("CursoController")
class CursoControllerTest {

    @Mock
    private CursoService cursoService;

    @InjectMocks
    private CursoController cursoController;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(cursoController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    @DisplayName("GET lista os cursos")
    void lista() throws Exception {
        Curso curso = new Curso();
        curso.setId("1");
        curso.setNome("Engenharia de Software");
        curso.setCreditos(240);
        when(cursoService.listar()).thenReturn(List.of(curso));

        mockMvc.perform(get("/api/cursos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].nome").value("Engenharia de Software"));
    }

    @Test
    @DisplayName("POST sem nome devolve 400 com a mensagem")
    void validacao() throws Exception {
        mockMvc.perform(post("/api/cursos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"\",\"creditos\":240}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensagem").exists());

        verify(cursoService, never()).criar(any(CursoRequest.class));
    }

    @Test
    @DisplayName("DELETE de curso com disciplinas devolve 400")
    void excluirEmUso() throws Exception {
        doThrow(new RegraNegocioException("O curso tem disciplinas ou alunos e nao pode ser excluido"))
                .when(cursoService).excluir("1");

        mockMvc.perform(delete("/api/cursos/1"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensagem").value("O curso tem disciplinas ou alunos e nao pode ser excluido"));
    }
}
