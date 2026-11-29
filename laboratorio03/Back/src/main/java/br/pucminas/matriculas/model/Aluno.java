package br.pucminas.matriculas.model;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

@Document("alunos")
@Getter
@Setter
@NoArgsConstructor
public class Aluno extends Usuario {

    @Indexed(unique = true)
    private String matricula;

    private String cursoId;

    @Override
    public Perfil getPerfil() {
        return Perfil.ALUNO;
    }
}
