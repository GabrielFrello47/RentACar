package br.com.senac.rentacar.domain.respository;

import br.com.senac.rentacar.domain.entities.EnumStatusLocacao;
import br.com.senac.rentacar.domain.entities.Locacao;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/** Porta de persistencia de locacoes: as consultas do painel sao filtradas pela empresa. */
@Repository
public interface LocacaoRepository extends JpaRepository<Locacao, Long> {

    List<Locacao> findByEmpresa_Id(Long empresaId);

    Optional<Locacao> findByIdAndEmpresa_Id(Long id, Long empresaId);

    List<Locacao> findByCliente_IdOrderByIdDesc(Long clienteId);

    boolean existsByCliente_IdAndStatus(Long clienteId, EnumStatusLocacao status);

    boolean existsByCliente_Id(Long clienteId);

    boolean existsByVeiculo_Id(Long veiculoId);
}
