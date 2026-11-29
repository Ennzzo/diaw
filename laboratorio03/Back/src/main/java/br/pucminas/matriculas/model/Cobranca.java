package br.pucminas.matriculas.model;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

// o que o sistema de cobrancas recebe: as disciplinas do aluno no semestre
@Document("cobrancas")
@Getter
@Setter
@NoArgsConstructor
public class Cobranca {

    @Id
    private String id;

    private String alunoId;

    private String curriculoId;

    private String semestre;

    private List<ItemCobranca> itens = new ArrayList<>();

    private double valorTotal;

    private LocalDateTime atualizadoEm;

    public void calcularTotal() {
        valorTotal = itens.stream().mapToDouble(ItemCobranca::valor).sum();
    }
}
