package br.pucminas.matriculas.model;

import lombok.NoArgsConstructor;
import org.springframework.data.mongodb.core.mapping.Document;

@Document("professores")
@NoArgsConstructor
public class Professor extends Usuario {

    @Override
    public Perfil getPerfil() {
        return Perfil.PROFESSOR;
    }
}
