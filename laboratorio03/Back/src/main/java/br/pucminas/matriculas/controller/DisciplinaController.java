package br.pucminas.matriculas.controller;

import br.pucminas.matriculas.dto.DisciplinaRequest;
import br.pucminas.matriculas.model.Disciplina;
import br.pucminas.matriculas.service.DisciplinaService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/disciplinas")
public class DisciplinaController {

    private final DisciplinaService disciplinaService;

    public DisciplinaController(DisciplinaService disciplinaService) {
        this.disciplinaService = disciplinaService;
    }

    @GetMapping
    public List<Disciplina> listar(@RequestParam(required = false) String cursoId) {
        return disciplinaService.listar(cursoId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('SECRETARIA')")
    public Disciplina criar(@RequestBody @Valid DisciplinaRequest dados) {
        return disciplinaService.criar(dados);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('SECRETARIA')")
    public Disciplina atualizar(@PathVariable String id, @RequestBody @Valid DisciplinaRequest dados) {
        return disciplinaService.atualizar(id, dados);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('SECRETARIA')")
    public void excluir(@PathVariable String id) {
        disciplinaService.excluir(id);
    }
}
