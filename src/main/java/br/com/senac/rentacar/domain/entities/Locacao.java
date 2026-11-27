package br.com.senac.rentacar.domain.entities;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Locacao {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private LocalDate dataInicio;

    private LocalDate dataFim;

    private Double valorTotal;

    // lado "muitos" das relacoes: varias locacoes para um cliente e para um veiculo (FK nesta tabela)
    @ManyToOne
    @JoinColumn(name = "cliente_id")
    private Cliente cliente;

    @ManyToOne
    @JoinColumn(name = "veiculo_id")
    private Veiculo veiculo;

    // multilocacao: empresa dona da locacao (a mesma do veiculo alugado)
    @ManyToOne
    @JoinColumn(name = "empresa_id")
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private Empresa empresa;

    // definido pelo sistema (null = locacao antiga, anterior ao controle de status)
    @Enumerated(EnumType.STRING)
    private EnumStatusLocacao status;

    private LocalDate dataDevolucao;

    private Integer quilometragemDevolucao;

    public boolean emAndamento() {
        return status == EnumStatusLocacao.EM_ANDAMENTO;
    }
}
