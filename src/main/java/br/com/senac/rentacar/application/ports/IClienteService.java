package br.com.senac.rentacar.application.ports;

import br.com.senac.rentacar.application.DTOs.*;

import java.util.List;

/**
 * PORTA (Inversao de Dependencia): caso de uso de clientes (CRUD da empresa logada).
 * Quem chama (controller / filtro) conhece so esta interface; a implementacao e o ClienteService.
 */
public interface IClienteService {

    List<ClienteResponse> listar();

    ClienteResponse buscar(Long id);

    ClienteResponse criar(ClienteRequest r);

    ClienteResponse atualizar(Long id, ClienteRequest r);

    boolean excluir(Long id);
}
