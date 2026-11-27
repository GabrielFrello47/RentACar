package br.com.senac.rentacar.application.DTOs;

import java.time.LocalDate;

/** "cliente" e "veiculo" sao os ids (o JSON aceita tanto 3 quanto "3"). */
public record LocacaoRequest(LocalDate dataInicio, LocalDate dataFim, Double valorTotal, Long cliente, Long veiculo) {
}
