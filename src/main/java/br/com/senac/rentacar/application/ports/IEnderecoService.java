package br.com.senac.rentacar.application.ports;

import br.com.senac.rentacar.application.DTOs.EnderecoResponse;

/**
 * PORTA (Inversao de Dependencia): consulta de endereco pelo CEP.
 * Quem chama (controller) conhece so esta interface; a implementacao e o EnderecoService.
 */
public interface IEnderecoService {

    EnderecoResponse buscarEndereco(String cep);
}
