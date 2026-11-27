package br.com.senac.rentacar.domain.entities;

import br.com.senac.rentacar.domain.valueobject.CPF;
import jakarta.persistence.*;
import lombok.*;

/**
 * Entidade de dominio pura: nao conhece DTOs (camada de aplicacao) nem o Spring Security.
 * A conversao para o principal de seguranca e feita na camada de aplicacao (UsuarioLogado).
 */
@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class Usuario {

    public static final String ROLE_ADMIN = "ROLE_ADMIN";
    public static final String ROLE_USER = "ROLE_USER";
    public static final String ROLE_CLIENTE = "ROLE_CLIENTE";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    private Long id;

    private String nome;

    @Embedded
    private CPF cpf;

    // nunca deve aparecer em log (toString) nem ser devolvida pela API
    @ToString.Exclude
    private String senha;

    private String email;

    private String role = ROLE_USER;

    // multilocacao: empresa (locadora) do usuario. O 1o administrador e criado junto com a empresa
    // (pelo desktop); os atendentes que ele cria herdam a mesma empresa.
    @ManyToOne
    @JoinColumn(name = "empresa_id")
    @ToString.Exclude
    private Empresa empresa;

    private EnumStatusUsuario status = EnumStatusUsuario.ATIVO;

    public Usuario(String nome, String cpf, String email, String senha, String role) {
        this.setCpf(new CPF(cpf));
        this.setNome(nome);
        this.setSenha(senha);
        this.setEmail(email);
        this.setRole(role);
    }

    public void setEmail(String email) {
        if (email == null || email.isBlank() || !email.contains("@")) {
            throw new IllegalArgumentException("Email Invalido!");
        }
        this.email = email.trim();
    }
}
