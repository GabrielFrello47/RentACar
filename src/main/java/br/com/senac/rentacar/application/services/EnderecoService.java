package br.com.senac.rentacar.application.services;

import br.com.senac.rentacar.application.DTOs.EnderecoResponse;
import br.com.senac.rentacar.application.ports.IEnderecoService;
import br.com.senac.rentacar.application.ports.IViaCepExternalRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/** Integracao externa: busca o endereco de um CEP na API do ViaCEP (via porta). */
@Service
public class EnderecoService implements IEnderecoService {

    @Autowired
    private IViaCepExternalRepository viaCepExternalRepository;

    @Override
    public EnderecoResponse buscarEndereco(String cep) {
        return viaCepExternalRepository.buscarEnderecoViaCepPorCep(cep);
    }
}
