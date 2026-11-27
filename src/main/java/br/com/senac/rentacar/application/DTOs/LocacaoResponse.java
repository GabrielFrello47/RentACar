package br.com.senac.rentacar.application.DTOs;

import br.com.senac.rentacar.domain.entities.EnumStatusLocacao;
import br.com.senac.rentacar.domain.entities.Locacao;

import java.time.LocalDate;

/** "cliente" e "veiculo" devolvem o id em texto, o mesmo formato que o front ja usa. */
public record LocacaoResponse(Long id, LocalDate dataInicio, LocalDate dataFim, Double valorTotal,
                              String cliente, String veiculo, EnumStatusLocacao status,
                              LocalDate dataDevolucao, Integer quilometragemDevolucao) {
    public LocacaoResponse(Locacao l) {
        this(l.getId(), l.getDataInicio(), l.getDataFim(), l.getValorTotal(),
                l.getCliente() == null ? null : String.valueOf(l.getCliente().getId()),
                l.getVeiculo() == null ? null : String.valueOf(l.getVeiculo().getId()),
                l.getStatus(), l.getDataDevolucao(), l.getQuilometragemDevolucao());
    }
}
