package br.pucminas.matriculas.controller;

import br.pucminas.matriculas.dto.CobrancaResponse;
import br.pucminas.matriculas.service.CobrancaService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/cobrancas")
public class CobrancaController {

    private final CobrancaService cobrancaService;

    public CobrancaController(CobrancaService cobrancaService) {
        this.cobrancaService = cobrancaService;
    }

    @GetMapping("/minhas")
    @PreAuthorize("hasRole('ALUNO')")
    public List<CobrancaResponse> minhas(Authentication auth) {
        return cobrancaService.listarDoAluno(auth.getName());
    }

    @GetMapping
    @PreAuthorize("hasRole('SECRETARIA')")
    public List<CobrancaResponse> todas() {
        return cobrancaService.listarTodas();
    }
}
