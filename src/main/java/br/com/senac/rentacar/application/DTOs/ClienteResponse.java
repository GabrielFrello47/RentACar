package br.com.senac.rentacar.application.DTOs;

import br.com.senac.rentacar.domain.entities.Cliente;

public record ClienteResponse(Long id, String nome, String cpf, String telefone, String email,
                              String cep, String logradouro, String numero, String bairro, String cidade, String uf) {
    public ClienteResponse(Cliente c) {
        this(c.getId(), c.getNome(), c.getCpf(), c.getTelefone(), c.getEmail(),
                c.getCep(), c.getLogradouro(), c.getNumero(), c.getBairro(), c.getCidade(), c.getUf());
    }
}
