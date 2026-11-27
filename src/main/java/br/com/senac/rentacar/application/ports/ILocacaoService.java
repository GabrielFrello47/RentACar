package br.com.senac.rentacar.application.ports;

import br.com.senac.rentacar.application.DTOs.*;

import java.util.List;

/**
 * PORTA (Inversao de Dependencia): caso de uso de locacoes: CRUD, devolucao e aluguel pela area do cliente.
 * Quem chama (controller / filtro) conhece so esta interface; a implementacao e o LocacaoService.
 */
public interface ILocacaoService {

    List<LocacaoResponse> listar();

    LocacaoResponse buscar(Long id);

    LocacaoResponse criar(LocacaoRequest r);

    LocacaoResponse atualizar(Long id, LocacaoRequest r);

    boolean excluir(Long id);

    DevolucaoResponse devolver(Long id, Integer quilometragemFinal);

    List<LocacaoResponse> listarDoCliente(String emailCliente);

    LocacaoResponse alugarComoCliente(String emailCliente, AlugarRequest req);
}
