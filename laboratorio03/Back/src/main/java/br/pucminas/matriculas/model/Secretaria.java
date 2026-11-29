package br.pucminas.matriculas.model;

import lombok.NoArgsConstructor;
import org.springframework.data.mongodb.core.mapping.Document;

@Document("secretaria")
@NoArgsConstructor
public class Secretaria extends Usuario {

    @Override
    public Perfil getPerfil() {
        return Perfil.SECRETARIA;
    }
}
