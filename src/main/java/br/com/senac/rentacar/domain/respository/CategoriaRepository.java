package br.com.senac.rentacar.domain.respository;

import br.com.senac.rentacar.domain.entities.Categoria;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/** Porta de persistencia de categorias: toda consulta e filtrada pela empresa (multilocacao). */
@Repository
public interface CategoriaRepository extends JpaRepository<Categoria, Long> {

    List<Categoria> findByEmpresa_Id(Long empresaId);

    Optional<Categoria> findByIdAndEmpresa_Id(Long id, Long empresaId);

    Optional<Categoria> findFirstByNomeIgnoreCaseAndEmpresa_Id(String nome, Long empresaId);
}
