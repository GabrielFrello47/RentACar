package br.com.senac.rentacar.application.ports;

import br.com.senac.rentacar.application.DTOs.*;

/**
 * PORTA (Inversao de Dependencia): recuperacao de senha por e-mail.
 * Quem chama (controller / filtro) conhece so esta interface; a implementacao e o RecuperarSenhaService.
 */
public interface IRecuperarSenhaService {

    void solicitar(String email);

    void redefinir(String token, String novaSenha);
}
