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
    public Long id;

    public LocalDate dataInicio;

    public LocalDate dataFim;

    public Double valorTotal;

    // lado "muitos" das relacoes: varias locacoes para um cliente e para um veiculo (FK nesta tabela)
    @ManyToOne
    @JoinColumn(name = "cliente_id")
    public Cliente cliente;

    @ManyToOne
    @JoinColumn(name = "veiculo_id")
    public Veiculo veiculo;

    // multilocacao: empresa dona da locacao (a mesma do veiculo alugado)
    @ManyToOne
    @JoinColumn(name = "empresa_id")
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    public Empresa empresa;

    // definido pelo sistema (null = locacao antiga, anterior ao controle de status)
    @Enumerated(EnumType.STRING)
    public EnumStatusLocacao status;

    public LocalDate dataDevolucao;

    public Integer quilometragemDevolucao;

    public boolean emAndamento() {
        return status == EnumStatusLocacao.EM_ANDAMENTO;
    }
}
