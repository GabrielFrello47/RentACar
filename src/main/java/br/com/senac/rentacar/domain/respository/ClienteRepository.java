package br.com.senac.rentacar.domain.respository;

import br.com.senac.rentacar.domain.entities.Cliente;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/** Porta de persistencia de clientes: as consultas do painel sao filtradas pela empresa. */
@Repository
public interface ClienteRepository extends JpaRepository<Cliente, Long> {

    List<Cliente> findByEmpresa_Id(Long empresaId);

    Optional<Cliente> findByIdAndEmpresa_Id(Long id, Long empresaId);

    // usado no auto-cadastro e na area do cliente (o cliente e identificado pelo e-mail do login)
    Optional<Cliente> findFirstByEmailIgnoreCase(String email);
}
