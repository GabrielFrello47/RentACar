package br.com.senac.rentacar.application.DTOs;

public record ClienteRequest(String nome, String cpf, String telefone, String email,
                             String cep, String logradouro, String numero, String bairro, String cidade, String uf) {
}
