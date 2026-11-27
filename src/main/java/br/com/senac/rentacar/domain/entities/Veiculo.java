package br.com.senac.rentacar.domain.entities;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Veiculo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String marca;

    private String modelo;

    private String placa;

    private String ano;

    private Double valorDiaria;

    // Regra central: veiculo EM_MANUTENCAO ou ALUGADO nao pode ser selecionado para nova locacao
    @Enumerated(EnumType.STRING)
    private EnumStatusVeiculo status = EnumStatusVeiculo.DISPONIVEL;

    // quilometragem atual do odometro
    private Integer quilometragem = 0;

    // quilometragem em que foi feita a ultima revisao (base do alerta de revisao)
    private Integer kmUltimaRevisao = 0;

    // multilocacao: empresa dona do veiculo (varios veiculos para uma empresa)
    @ManyToOne
    @JoinColumn(name = "empresa_id")
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private Empresa empresa;

    @ManyToOne
    @JoinColumn(name = "categoria_id")
    private Categoria categoria;

    // veiculos cadastrados antes destas colunas existirem vem com null do banco
    public EnumStatusVeiculo getStatus() {
        return status == null ? EnumStatusVeiculo.DISPONIVEL : status;
    }

    public Integer getQuilometragem() {
        return quilometragem == null ? 0 : quilometragem;
    }

    public Integer getKmUltimaRevisao() {
        return kmUltimaRevisao == null ? 0 : kmUltimaRevisao;
    }
}
