package br.pucminas.matriculas.controller;

import br.pucminas.matriculas.dto.ProfessorRequest;
import br.pucminas.matriculas.dto.UsuarioResponse;
import br.pucminas.matriculas.service.ProfessorService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/professores")
@PreAuthorize("hasRole('SECRETARIA')")
public class ProfessorController {

    private final ProfessorService professorService;

    public ProfessorController(ProfessorService professorService) {
        this.professorService = professorService;
    }

    @GetMapping
    public List<UsuarioResponse> listar() {
        return professorService.listar().stream().map(UsuarioResponse::from).toList();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public UsuarioResponse criar(@RequestBody @Valid ProfessorRequest dados) {
        return UsuarioResponse.from(professorService.criar(dados));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluir(@PathVariable String id) {
        professorService.excluir(id);
    }
}
