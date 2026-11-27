package br.com.senac.rentacar.application.ports;

import br.com.senac.rentacar.application.DTOs.*;
import br.com.senac.rentacar.domain.entities.Usuario;
import com.auth0.jwt.exceptions.JWTVerificationException;

/**
 * PORTA (Inversao de Dependencia): gerar e validar o token JWT (usada pelo JwtFilter da infraestrutura).
 * Quem chama (controller / filtro) conhece so esta interface; a implementacao e o TokenService.
 */
public interface ITokenService {

    String gerarToken(Usuario usuario);

    UsuarioLogado verificarToken(String token) throws JWTVerificationException;
}
