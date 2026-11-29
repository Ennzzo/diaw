package br.pucminas.matriculas.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ProfessorRequest(@NotBlank String nome, @NotBlank String login, @NotBlank @Size(min = 4) String senha) {
}
