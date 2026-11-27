package br.com.senac.rentacar.domain.entities;

import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

/**
 * Multilocacao (multi-empresa): a Empresa e a locadora.
 * Tudo o que o sistema cadastra (usuarios, categorias, veiculos, clientes e locacoes) pertence a uma empresa,
 * e cada usuario so enxerga os dados da empresa dele.
 */
@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Empresa {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String razaoSocial;

    private String cnpj;

    private String nomeFantasia;

    // lado "um" das relacoes: a empresa tem varios ... (o dono da FK e o outro lado, coluna empresa_id)
    @OneToMany(mappedBy = "empresa")
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private List<Usuario> usuarios = new ArrayList<>();

    @OneToMany(mappedBy = "empresa")
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private List<Categoria> categorias = new ArrayList<>();

    @OneToMany(mappedBy = "empresa")
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private List<Veiculo> veiculos = new ArrayList<>();

    @OneToMany(mappedBy = "empresa")
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private List<Cliente> clientes = new ArrayList<>();

    @OneToMany(mappedBy = "empresa")
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private List<Locacao> locacoes = new ArrayList<>();
}
