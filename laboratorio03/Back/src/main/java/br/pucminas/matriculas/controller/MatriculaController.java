package br.pucminas.matriculas.controller;

import br.pucminas.matriculas.dto.MatriculaRequest;
import br.pucminas.matriculas.dto.MatriculaResponse;
import br.pucminas.matriculas.model.Matricula;
import br.pucminas.matriculas.service.MatriculaService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/matriculas")
@PreAuthorize("hasRole('ALUNO')")
public class MatriculaController {

    private final MatriculaService matriculaService;

    public MatriculaController(MatriculaService matriculaService) {
        this.matriculaService = matriculaService;
    }

    @GetMapping
    public List<MatriculaResponse> minhas(Authentication auth) {
        return matriculaService.listarDoAluno(auth.getName());
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Matricula matricular(Authentication auth, @RequestBody @Valid MatriculaRequest dados) {
        return matriculaService.matricular(auth.getName(), dados);
    }

    @PatchMapping("/{id}/cancelar")
    public Matricula cancelar(Authentication auth, @PathVariable String id) {
        return matriculaService.cancelar(auth.getName(), id);
    }
}
