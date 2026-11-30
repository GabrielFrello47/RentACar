package br.com.senac.rentacar.domain.entities;

import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Cliente {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nome;

    private String cpf;

    private String telefone;

    private String email;

    // endereco: preenchido pelo front com a consulta ao ViaCEP (integracao externa)
    private String cep;

    private String logradouro;

    private String numero;

    private String bairro;

    private String cidade;

    private String uf;

    // multilocacao: empresa dona do cadastro (null = cliente que se cadastrou sozinho pelo site)
    @ManyToOne
    @JoinColumn(name = "empresa_id")
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private Empresa empresa;

    // lado "um" da relacao: um cliente tem varias locacoes (o dono da FK e Locacao.cliente)
    @OneToMany(mappedBy = "cliente")
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private List<Locacao> locacoes = new ArrayList<>();
}
