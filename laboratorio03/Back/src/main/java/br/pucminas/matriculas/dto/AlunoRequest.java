package br.pucminas.matriculas.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record AlunoRequest(@NotBlank String nome, @NotBlank String login, @NotBlank @Size(min = 4) String senha,
                           @NotBlank String matricula, @NotBlank String cursoId) {
}
