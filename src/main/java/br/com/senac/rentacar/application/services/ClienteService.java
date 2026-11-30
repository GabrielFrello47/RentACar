package br.com.senac.rentacar.application.services;

import br.com.senac.rentacar.application.ports.IClienteService;
import br.com.senac.rentacar.application.DTOs.ClienteRequest;
import br.com.senac.rentacar.application.DTOs.ClienteResponse;
import br.com.senac.rentacar.domain.entities.Cliente;
import br.com.senac.rentacar.domain.repository.ClienteRepository;
import br.com.senac.rentacar.domain.repository.LocacaoRepository;
import br.com.senac.rentacar.domain.valueobject.CPF;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ClienteService implements IClienteService {

    @Autowired
    private ClienteRepository clienteRepository;

    @Autowired
    private LocacaoRepository locacaoRepository;

    @Autowired
    private CpfDuplicidade cpfDuplicidade;

    @Autowired
    private ContextoUsuario contexto;

    @Override
    public List<ClienteResponse> listar() {
        return clienteRepository.findByEmpresa_Id(contexto.empresaId()).stream().map(ClienteResponse::new).toList();
    }

    /** @return null se o cliente nao existe (ou e de outra empresa) */
    @Override
    public ClienteResponse buscar(Long id) {
        return clienteRepository.findByIdAndEmpresa_Id(id, contexto.empresaId()).map(ClienteResponse::new).orElse(null);
    }

    @Transactional
    @Override
    public ClienteResponse criar(ClienteRequest r) {
        Long empresaId = contexto.empresaId();
        validar(r, null, empresaId);

        Cliente novo = new Cliente();
        copiar(r, novo);
        novo.setEmpresa(contexto.empresa());
        return new ClienteResponse(clienteRepository.save(novo));
    }

    /** @return null se o cliente nao existe (ou e de outra empresa) */
    @Transactional
    @Override
    public ClienteResponse atualizar(Long id, ClienteRequest r) {
        Long empresaId = contexto.empresaId();
        validar(r, id, empresaId);

        Cliente banco = clienteRepository.findByIdAndEmpresa_Id(id, empresaId).orElse(null);
        if (banco == null) {
            return null;
        }
        copiar(r, banco);
        return new ClienteResponse(clienteRepository.save(banco));
    }

    /** @return false se o cliente nao existe (ou e de outra empresa) */
    @Transactional
    @Override
    public boolean excluir(Long id) {
        Cliente banco = clienteRepository.findByIdAndEmpresa_Id(id, contexto.empresaId()).orElse(null);
        if (banco == null) {
            return false;
        }
        // o historico de locacoes referencia o cliente (chave estrangeira): nao pode ficar orfao
        if (locacaoRepository.existsByCliente_Id(id)) {
            throw new IllegalArgumentException("Cliente com locacoes registradas nao pode ser excluido!");
        }
        clienteRepository.delete(banco);
        return true;
    }

    private void copiar(ClienteRequest origem, Cliente destino) {
        destino.setNome(origem.nome());
        destino.setCpf(origem.cpf());
        destino.setTelefone(origem.telefone());
        destino.setEmail(origem.email());
        destino.setCep(origem.cep());
        destino.setLogradouro(origem.logradouro());
        destino.setNumero(origem.numero());
        destino.setBairro(origem.bairro());
        destino.setCidade(origem.cidade());
        destino.setUf(origem.uf());
    }

    private void validar(ClienteRequest c, Long idAtual, Long empresaId) {
        if (c == null || c.nome() == null || c.nome().isBlank()) {
            throw new IllegalArgumentException("Informe o nome do cliente!");
        }
        if (!CPF.isValidCpf(c.cpf())) {
            throw new IllegalArgumentException("CPF Invalido!");
        }
        if (cpfDuplicidade.clienteJaTem(c.cpf(), idAtual, empresaId)) {
            throw new IllegalArgumentException("Ja existe um cliente com este CPF!");
        }
        if (c.email() != null && !c.email().isBlank() && !c.email().contains("@")) {
            throw new IllegalArgumentException("Email Invalido!");
        }
    }
}
