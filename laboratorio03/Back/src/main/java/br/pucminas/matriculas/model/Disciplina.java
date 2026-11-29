package br.pucminas.matriculas.model;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

@Document("disciplinas")
@Getter
@Setter
@NoArgsConstructor
public class Disciplina {

    @Id
    private String id;

    @Indexed(unique = true)
    private String codigo;

    private String nome;

    private int creditos;

    private String cursoId;
}
