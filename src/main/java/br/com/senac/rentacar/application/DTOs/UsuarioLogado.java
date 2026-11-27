package br.com.senac.rentacar.application.DTOs;

import br.com.senac.rentacar.domain.entities.Usuario;
import br.com.senac.rentacar.domain.valueobject.CPF;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import java.util.Collection;
import java.util.List;

/** Principal de seguranca: quem esta logado (dono do token), incluindo a empresa usada na multilocacao. */
public record UsuarioLogado(Long id, String email, CPF cpf,
                            Long empresaId,
                            Collection<? extends GrantedAuthority> authorities) {

    public UsuarioLogado(Usuario usuario){
        this(
                usuario.getId(),
                usuario.getEmail(),
                usuario.getCpf(),
                usuario.getEmpresa() != null ? usuario.getEmpresa().getId() : null,
                List.of(new SimpleGrantedAuthority(usuario.getRole()))
        );
    }
}
