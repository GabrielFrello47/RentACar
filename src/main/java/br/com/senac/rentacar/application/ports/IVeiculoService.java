package br.com.senac.rentacar.application.ports;

import br.com.senac.rentacar.application.DTOs.*;

import java.util.List;

/**
 * PORTA (Inversao de Dependencia): caso de uso de veiculos: CRUD, vitrine publica e registro de revisao.
 * Quem chama (controller / filtro) conhece so esta interface; a implementacao e o VeiculoService.
 */
public interface IVeiculoService {

    List<VeiculoResponse> listar(boolean apenasDisponiveis);

    List<VeiculoPublicoResponse> listarPublicos();

    VeiculoResponse buscar(Long id);

    VeiculoResponse criar(VeiculoRequest r);

    VeiculoResponse atualizar(Long id, VeiculoRequest r);

    boolean excluir(Long id);

    VeiculoResponse registrarRevisao(Long id);
}
