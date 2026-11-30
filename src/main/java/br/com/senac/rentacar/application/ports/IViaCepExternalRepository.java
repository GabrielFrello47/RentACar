package br.com.senac.rentacar.application.ports;

import br.com.senac.rentacar.application.DTOs.EnderecoResponse;

/**
 * PORTA (Inversao de Dependencia) para o servico externo ViaCEP.
 * A aplicacao diz O QUE precisa (o endereco de um CEP); a implementacao que chama a API
 * fica na infraestrutura (infrastructure/external/ViaCepExternalRepository).
 */
public interface IViaCepExternalRepository {

    EnderecoResponse buscarEnderecoViaCepPorCep(String cep);
}
