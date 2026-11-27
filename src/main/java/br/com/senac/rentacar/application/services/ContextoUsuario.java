package br.com.senac.rentacar.application.services;

import br.com.senac.rentacar.application.DTOs.UsuarioLogado;
import br.com.senac.rentacar.domain.entities.Empresa;
import br.com.senac.rentacar.domain.respository.EmpresaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

/**
 * Quem esta fazendo a requisicao. A empresa vem SEMPRE do token (nunca do corpo da requisicao),
 * e e ela que filtra todas as consultas: e a base da multilocacao.
 */
@Component
public class ContextoUsuario {

    @Autowired
    private EmpresaRepository empresaRepository;

    public UsuarioLogado logado() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !(auth.getPrincipal() instanceof UsuarioLogado usuario)) {
            throw new AccessDeniedException("Usuario nao autenticado!");
        }
        return usuario;
    }

    /** Empresa do usuario logado (obrigatoria para usar o painel). */
    public Long empresaId() {
        Long empresaId = logado().empresaId();
        if (empresaId == null) {
            throw new AccessDeniedException("Usuario sem empresa vinculada!");
        }
        return empresaId;
    }

    /** Empresa do usuario logado, usada para vincular os novos cadastros (setEmpresa). */
    public Empresa empresa() {
        return empresaRepository.findById(empresaId())
                .orElseThrow(() -> new AccessDeniedException("Empresa nao encontrada!"));
    }
}
