package br.pucminas.matriculas.controller;

import br.pucminas.matriculas.dto.CurriculoRequest;
import br.pucminas.matriculas.dto.TurmaRequest;
import br.pucminas.matriculas.dto.TurmaResponse;
import br.pucminas.matriculas.model.Curriculo;
import br.pucminas.matriculas.service.CurriculoService;
import br.pucminas.matriculas.service.TurmaService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/curriculos")
public class CurriculoController {

    private final CurriculoService curriculoService;
    private final TurmaService turmaService;

    public CurriculoController(CurriculoService curriculoService, TurmaService turmaService) {
        this.curriculoService = curriculoService;
        this.turmaService = turmaService;
    }

    @GetMapping
    public List<Curriculo> listar() {
        return curriculoService.listar();
    }

    // 204 quando nao ha periodo de matriculas aberto
    @GetMapping("/aberto")
    public ResponseEntity<Curriculo> aberto() {
        return curriculoService.buscarAberto()
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.noContent().build());
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('SECRETARIA')")
    public Curriculo gerar(@RequestBody @Valid CurriculoRequest dados) {
        return curriculoService.gerar(dados);
    }

    @PatchMapping("/{id}/abrir")
    @PreAuthorize("hasRole('SECRETARIA')")
    public Curriculo abrir(@PathVariable String id) {
        return curriculoService.abrirMatriculas(id);
    }

    @PatchMapping("/{id}/encerrar")
    @PreAuthorize("hasRole('SECRETARIA')")
    public Curriculo encerrar(@PathVariable String id) {
        return curriculoService.encerrarMatriculas(id);
    }

    @GetMapping("/{id}/turmas")
    public List<TurmaResponse> turmas(@PathVariable String id) {
        return turmaService.listarPorCurriculo(id);
    }

    @PostMapping("/{id}/turmas")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('SECRETARIA')")
    public TurmaResponse adicionarTurma(@PathVariable String id, @RequestBody @Valid TurmaRequest dados) {
        return turmaService.adicionar(id, dados);
    }
}
