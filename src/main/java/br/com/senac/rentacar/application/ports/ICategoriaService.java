package br.com.senac.rentacar.application.ports;

import br.com.senac.rentacar.application.DTOs.*;

import java.util.List;

/**
 * PORTA (Inversao de Dependencia): caso de uso de categorias (CRUD da empresa logada).
 * Quem chama (controller / filtro) conhece so esta interface; a implementacao e o CategoriaService.
 */
public interface ICategoriaService {

    List<CategoriaResponse> listar();

    CategoriaResponse buscar(Long id);

    CategoriaResponse criar(CategoriaRequest r);

    CategoriaResponse atualizar(Long id, CategoriaRequest r);

    boolean excluir(Long id);
}
