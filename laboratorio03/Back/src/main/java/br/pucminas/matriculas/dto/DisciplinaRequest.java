package br.pucminas.matriculas.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

public record DisciplinaRequest(@NotBlank String codigo, @NotBlank String nome, @Positive int creditos,
                                @NotBlank String cursoId) {
}
