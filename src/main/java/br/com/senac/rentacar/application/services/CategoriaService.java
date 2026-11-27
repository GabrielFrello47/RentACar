package br.com.senac.rentacar.application.services;

import br.com.senac.rentacar.application.ports.ICategoriaService;
import br.com.senac.rentacar.application.DTOs.CategoriaRequest;
import br.com.senac.rentacar.application.DTOs.CategoriaResponse;
import br.com.senac.rentacar.domain.entities.Categoria;
import br.com.senac.rentacar.domain.repository.CategoriaRepository;
import br.com.senac.rentacar.domain.repository.VeiculoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CategoriaService implements ICategoriaService {

    @Autowired
    private CategoriaRepository categoriaRepository;

    @Autowired
    private VeiculoRepository veiculoRepository;

    @Autowired
    private ContextoUsuario contexto;

    @Override
    public List<CategoriaResponse> listar() {
        return categoriaRepository.findByEmpresa_Id(contexto.empresaId()).stream().map(CategoriaResponse::new).toList();
    }

    /** @return null se a categoria nao existe (ou e de outra empresa) */
    @Override
    public CategoriaResponse buscar(Long id) {
        return categoriaRepository.findByIdAndEmpresa_Id(id, contexto.empresaId()).map(CategoriaResponse::new).orElse(null);
    }

    @Transactional
    @Override
    public CategoriaResponse criar(CategoriaRequest r) {
        Long empresaId = contexto.empresaId();
        validar(r, null, empresaId);

        Categoria nova = new Categoria();
        nova.setNome(r.nome().trim());
        nova.setDescricao(r.descricao());
        nova.setEmpresa(contexto.empresa());
        return new CategoriaResponse(categoriaRepository.save(nova));
    }

    /** @return null se a categoria nao existe (ou e de outra empresa) */
    @Transactional
    @Override
    public CategoriaResponse atualizar(Long id, CategoriaRequest r) {
        Long empresaId = contexto.empresaId();
        Categoria banco = categoriaRepository.findByIdAndEmpresa_Id(id, empresaId).orElse(null);
        if (banco == null) {
            return null;
        }
        validar(r, id, empresaId);

        banco.setNome(r.nome().trim());
        banco.setDescricao(r.descricao());
        return new CategoriaResponse(categoriaRepository.save(banco));
    }

    /** @return false se a categoria nao existe (ou e de outra empresa) */
    @Transactional
    @Override
    public boolean excluir(Long id) {
        Categoria banco = categoriaRepository.findByIdAndEmpresa_Id(id, contexto.empresaId()).orElse(null);
        if (banco == null) {
            return false;
        }
        if (veiculoRepository.existsByCategoria_Id(id)) {
            throw new IllegalArgumentException("Categoria em uso por veiculos: nao pode ser excluida!");
        }
        categoriaRepository.delete(banco);
        return true;
    }

    private void validar(CategoriaRequest r, Long idAtual, Long empresaId) {
        if (r == null || r.nome() == null || r.nome().isBlank()) {
            throw new IllegalArgumentException("Informe o nome da categoria!");
        }
        var existente = categoriaRepository.findFirstByNomeIgnoreCaseAndEmpresa_Id(r.nome().trim(), empresaId).orElse(null);
        if (existente != null && !existente.getId().equals(idAtual)) {
            throw new IllegalArgumentException("Ja existe uma categoria com este nome!");
        }
    }
}
