package br.pucminas.matriculas.controller;

import br.pucminas.matriculas.dto.AlunoMatriculadoResponse;
import br.pucminas.matriculas.dto.TurmaResponse;
import br.pucminas.matriculas.service.AuthService;
import br.pucminas.matriculas.service.TurmaService;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/turmas")
public class TurmaController {

    private final TurmaService turmaService;
    private final AuthService authService;

    public TurmaController(TurmaService turmaService, AuthService authService) {
        this.turmaService = turmaService;
        this.authService = authService;
    }

    @GetMapping("/minhas")
    @PreAuthorize("hasRole('PROFESSOR')")
    public List<TurmaResponse> minhas(Authentication auth) {
        return turmaService.listarDoProfessor(auth.getName());
    }

    @GetMapping("/{id}/alunos")
    @PreAuthorize("hasAnyRole('PROFESSOR', 'SECRETARIA')")
    public List<AlunoMatriculadoResponse> alunos(Authentication auth, @PathVariable String id) {
        return turmaService.listarAlunos(id, authService.usuarioLogado(auth.getName()));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('SECRETARIA')")
    public void remover(@PathVariable String id) {
        turmaService.remover(id);
    }
}
