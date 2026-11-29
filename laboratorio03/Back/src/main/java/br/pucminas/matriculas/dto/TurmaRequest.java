package br.pucminas.matriculas.dto;

import jakarta.validation.constraints.NotBlank;

public record TurmaRequest(@NotBlank String disciplinaId, @NotBlank String professorId) {
}
