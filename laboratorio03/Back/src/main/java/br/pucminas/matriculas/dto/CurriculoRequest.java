package br.pucminas.matriculas.dto;

import jakarta.validation.constraints.Pattern;

public record CurriculoRequest(
        @Pattern(regexp = "\\d{4}/[12]", message = "use o formato 2027/1") String semestre) {
}
