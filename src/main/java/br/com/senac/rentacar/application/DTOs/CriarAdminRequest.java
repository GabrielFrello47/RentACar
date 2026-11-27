package br.com.senac.rentacar.application.DTOs;

/** Bootstrapping: dados da empresa (locadora) e do 1o administrador, enviados pelo desktop JavaFX. */
public record CriarAdminRequest(String nome, String email, String senha, String cpf, String secretKey,
                                String razaoSocial, String nomeFantasia, String cnpj) {
}
