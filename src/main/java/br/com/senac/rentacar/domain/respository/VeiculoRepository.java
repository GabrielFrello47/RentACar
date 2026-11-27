package br.com.senac.rentacar.domain.respository;

import br.com.senac.rentacar.domain.entities.EnumStatusVeiculo;
import br.com.senac.rentacar.domain.entities.Veiculo;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/** Porta de persistencia de veiculos: as consultas do painel sao filtradas pela empresa. */
@Repository
public interface VeiculoRepository extends JpaRepository<Veiculo, Long> {

    boolean existsByCategoria_Id(Long categoriaId);

    List<Veiculo> findByEmpresa_Id(Long empresaId);

    List<Veiculo> findByEmpresa_IdAndStatus(Long empresaId, EnumStatusVeiculo status);

    Optional<Veiculo> findByIdAndEmpresa_Id(Long id, Long empresaId);

    Optional<Veiculo> findFirstByPlacaIgnoreCaseAndEmpresa_Id(String placa, Long empresaId);

    // vitrine publica e area do cliente: veiculos de todas as lojas
    List<Veiculo> findByStatus(EnumStatusVeiculo status);

    // trava a linha: duas locacoes simultaneas do mesmo veiculo nao passam juntas pela regra de disponibilidade
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select v from Veiculo v where v.id = :id and v.empresa.id = :empresaId")
    Optional<Veiculo> buscarParaAtualizar(@Param("id") Long id, @Param("empresaId") Long empresaId);

    // usado so no fluxo do cliente do site (o veiculo pode ser de qualquer loja)
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select v from Veiculo v where v.id = :id")
    Optional<Veiculo> buscarParaAtualizar(@Param("id") Long id);
}
