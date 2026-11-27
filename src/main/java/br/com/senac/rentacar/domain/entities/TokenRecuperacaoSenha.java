package br.com.senac.rentacar.domain.entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.time.LocalDateTime;

/** Token de uso unico enviado por e-mail para o usuario redefinir a senha. */
@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "token_recuperacao_senha")
public class TokenRecuperacaoSenha {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String token;

    @ManyToOne(optional = false)
    @JoinColumn(name = "usuario_id")
    @ToString.Exclude
    private Usuario usuario;

    private LocalDateTime expiraEm;

    private boolean usado = false;

    public TokenRecuperacaoSenha(String token, Usuario usuario, LocalDateTime expiraEm) {
        this.token = token;
        this.usuario = usuario;
        this.expiraEm = expiraEm;
    }

    public boolean valido() {
        return !usado && expiraEm != null && expiraEm.isAfter(LocalDateTime.now());
    }
}
