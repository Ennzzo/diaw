package br.pucminas.matriculas.model;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document("cursos")
@Getter
@Setter
@NoArgsConstructor
public class Curso {

    @Id
    private String id;

    private String nome;

    private int creditos;
}
