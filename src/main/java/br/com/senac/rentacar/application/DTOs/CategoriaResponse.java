package br.com.senac.rentacar.application.DTOs;

import br.com.senac.rentacar.domain.entities.Categoria;

public record CategoriaResponse(Long id, String nome, String descricao) {
    public CategoriaResponse(Categoria c) {
        this(c.getId(), c.getNome(), c.getDescricao());
    }
}
