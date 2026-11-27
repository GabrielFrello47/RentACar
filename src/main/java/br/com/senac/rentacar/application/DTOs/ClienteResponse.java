package br.com.senac.rentacar.application.DTOs;

import br.com.senac.rentacar.domain.entities.Cliente;

public record ClienteResponse(Long id, String nome, String cpf, String telefone, String email) {
    public ClienteResponse(Cliente c) {
        this(c.getId(), c.getNome(), c.getCpf(), c.getTelefone(), c.getEmail());
    }
}
