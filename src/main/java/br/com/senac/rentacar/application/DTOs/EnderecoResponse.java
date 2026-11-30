package br.com.senac.rentacar.application.DTOs;

public record EnderecoResponse(String cep, String logradouro, String bairro, String cidade, String uf) {
}
