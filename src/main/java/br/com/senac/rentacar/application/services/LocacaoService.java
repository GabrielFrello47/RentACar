package br.com.senac.rentacar.application.services;

import br.com.senac.rentacar.application.ports.ILocacaoService;
import br.com.senac.rentacar.application.DTOs.AlugarRequest;
import br.com.senac.rentacar.application.DTOs.DevolucaoResponse;
import br.com.senac.rentacar.application.DTOs.LocacaoRequest;
import br.com.senac.rentacar.application.DTOs.LocacaoResponse;
import br.com.senac.rentacar.domain.entities.Cliente;
import br.com.senac.rentacar.domain.entities.EnumStatusLocacao;
import br.com.senac.rentacar.domain.entities.EnumStatusVeiculo;
import br.com.senac.rentacar.domain.entities.Locacao;
import br.com.senac.rentacar.domain.entities.Veiculo;
import br.com.senac.rentacar.domain.repository.ClienteRepository;
import br.com.senac.rentacar.domain.repository.LocacaoRepository;
import br.com.senac.rentacar.domain.repository.VeiculoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;

@Service
public class LocacaoService implements ILocacaoService {

    @jakarta.persistence.PersistenceContext
    private jakarta.persistence.EntityManager em;

    @Autowired
    private LocacaoRepository locacaoRepository;

    @Autowired
    private VeiculoRepository veiculoRepository;

    @Autowired
    private ClienteRepository clienteRepository;

    @Autowired
    private VeiculoService veiculoService;

    @Autowired
    private ContextoUsuario contexto;

    // ------------------------------------------------------------------ consultas (sempre da empresa do usuario)

    @Override
    public List<LocacaoResponse> listar() {
        return locacaoRepository.findByEmpresa_Id(contexto.empresaId()).stream().map(LocacaoResponse::new).toList();
    }

    /** @return null se a locacao nao existe (ou e de outra empresa) */
    @Override
    public LocacaoResponse buscar(Long id) {
        return locacaoRepository.findByIdAndEmpresa_Id(id, contexto.empresaId()).map(LocacaoResponse::new).orElse(null);
    }

    // ------------------------------------------------------------------ painel (atendente / admin)

    /**
     * REGRA CENTRAL: veiculo com status EM_MANUTENCAO ou ALUGADO nao pode ser usado em nova locacao.
     * Ao criar, o veiculo passa a ALUGADO.
     */
    @Transactional
    @Override
    public LocacaoResponse criar(LocacaoRequest r) {
        Long empresaId = contexto.empresaId();
        validarDados(r);
        Cliente cliente = clienteRepository.findByIdAndEmpresa_Id(r.cliente(), empresaId)
                .orElseThrow(() -> new IllegalArgumentException("Cliente nao encontrado!"));
        Veiculo veiculo = exigirVeiculoDisponivel(travarVeiculoDaEmpresa(r.veiculo(), empresaId));

        Locacao nova = new Locacao();
        copiarDados(r, nova);
        nova.setCliente(cliente);
        return new LocacaoResponse(abrirLocacao(nova, veiculo));
    }

    /** @return null se a locacao nao existe (ou e de outra empresa) */
    @Transactional
    @Override
    public LocacaoResponse atualizar(Long id, LocacaoRequest r) {
        Long empresaId = contexto.empresaId();
        Locacao banco = locacaoRepository.findByIdAndEmpresa_Id(id, empresaId).orElse(null);
        if (banco == null) {
            return null;
        }
        validarDados(r);
        Cliente cliente = clienteRepository.findByIdAndEmpresa_Id(r.cliente(), empresaId)
                .orElseThrow(() -> new IllegalArgumentException("Cliente nao encontrado!"));

        Long idAtual = banco.getVeiculo() == null ? null : banco.getVeiculo().getId();
        if (!r.veiculo().equals(idAtual)) {
            if (!banco.emAndamento()) {
                throw new IllegalArgumentException("Locacao finalizada nao pode trocar de veiculo!");
            }
            // troca de veiculo numa locacao em andamento: o novo tambem precisa estar disponivel
            Veiculo novo = exigirVeiculoDisponivel(travarVeiculoDaEmpresa(r.veiculo(), empresaId));
            novo.setStatus(EnumStatusVeiculo.ALUGADO);
            veiculoRepository.save(novo);
            liberarVeiculo(idAtual, empresaId);
            banco.setVeiculo(novo);
        }

        banco.setCliente(cliente);
        copiarDados(r, banco);
        return new LocacaoResponse(locacaoRepository.save(banco));
    }

    /** @return false se a locacao nao existe (ou e de outra empresa) */
    @Transactional
    @Override
    public boolean excluir(Long id) {
        Long empresaId = contexto.empresaId();
        Locacao banco = locacaoRepository.findByIdAndEmpresa_Id(id, empresaId).orElse(null);
        if (banco == null) {
            return false;
        }
        if (banco.emAndamento()) {
            liberarVeiculo(banco.getVeiculo().getId(), empresaId);
        }
        locacaoRepository.delete(banco);
        return true;
    }

    /**
     * Devolucao: finaliza a locacao, libera o veiculo, atualiza a quilometragem e
     * DIFERENCIAL: avisa se o veiculo passou do limite de km desde a ultima revisao.
     *
     * @return null se a locacao nao existe (ou e de outra empresa)
     */
    @Transactional
    @Override
    public DevolucaoResponse devolver(Long id, Integer quilometragemFinal) {
        Long empresaId = contexto.empresaId();
        Locacao locacao = locacaoRepository.findByIdAndEmpresa_Id(id, empresaId).orElse(null);
        if (locacao == null) {
            return null;
        }
        if (!locacao.emAndamento()) {
            throw new IllegalArgumentException("Esta locacao ja foi finalizada!");
        }
        if (quilometragemFinal == null || quilometragemFinal < 0) {
            throw new IllegalArgumentException("Informe a quilometragem final do veiculo!");
        }

        Veiculo veiculo = travarVeiculoDaEmpresa(locacao.getVeiculo().getId(), empresaId)
                .orElseThrow(() -> new IllegalArgumentException("Veiculo da locacao nao encontrado!"));

        if (quilometragemFinal < veiculo.getQuilometragem()) {
            throw new IllegalArgumentException("A quilometragem final nao pode ser menor que a atual do veiculo ("
                    + veiculo.getQuilometragem() + " km)!");
        }

        veiculo.setQuilometragem(quilometragemFinal);
        if (veiculo.getStatus() == EnumStatusVeiculo.ALUGADO) {
            veiculo.setStatus(EnumStatusVeiculo.DISPONIVEL);
        }
        veiculoRepository.save(veiculo);

        locacao.setStatus(EnumStatusLocacao.FINALIZADA);
        locacao.setQuilometragemDevolucao(quilometragemFinal);
        locacao.setDataDevolucao(LocalDate.now());
        locacaoRepository.save(locacao);

        int desdeRevisao = quilometragemFinal - veiculo.getKmUltimaRevisao();
        int limite = veiculoService.getLimiteRevisaoKm();
        boolean alerta = desdeRevisao >= limite;

        String nomeVeiculo = veiculo.getMarca() + " " + veiculo.getModelo() + " (" + veiculo.getPlaca() + ")";
        String mensagem = alerta
                ? "ALERTA DE REVISAO: " + nomeVeiculo + " ja rodou " + desdeRevisao
                  + " km desde a ultima revisao (limite: " + limite + " km). Encaminhe para revisao."
                : "Devolucao registrada. " + nomeVeiculo + " rodou " + desdeRevisao
                  + " km desde a ultima revisao (limite: " + limite + " km).";

        return new DevolucaoResponse(locacao.getId(), veiculo.getId(), quilometragemFinal,
                desdeRevisao, limite, alerta, mensagem);
    }

    // ------------------------------------------------------------------ area do cliente (ROLE_CLIENTE)

    /** As locacoes do proprio cliente (identificado pelo e-mail do login). */
    @Override
    public List<LocacaoResponse> listarDoCliente(String emailCliente) {
        return clienteRepository.findFirstByEmailIgnoreCase(emailCliente)
                .map(c -> locacaoRepository.findByCliente_IdOrderByIdDesc(c.getId()).stream().map(LocacaoResponse::new).toList())
                .orElse(List.of());
    }

    /**
     * O cliente aluga pelo site: o servidor calcula o valor (diaria x dias) e a locacao fica na empresa
     * dona do veiculo escolhido. A regra de veiculo indisponivel continua valendo.
     */
    @Transactional
    @Override
    public LocacaoResponse alugarComoCliente(String emailCliente, AlugarRequest req) {
        Cliente cliente = clienteRepository.findFirstByEmailIgnoreCase(emailCliente).orElse(null);
        if (cliente == null) {
            throw new IllegalArgumentException("Cadastro de cliente nao encontrado!");
        }
        if (req == null || req.veiculoId() == null || req.dataInicio() == null || req.dataFim() == null) {
            throw new IllegalArgumentException("Informe o veiculo e as datas!");
        }
        if (req.dataInicio().isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("A data de inicio nao pode ser no passado!");
        }
        if (req.dataFim().isBefore(req.dataInicio())) {
            throw new IllegalArgumentException("A data de fim nao pode ser anterior a data de inicio!");
        }
        long dias = Math.max(1, ChronoUnit.DAYS.between(req.dataInicio(), req.dataFim()));
        if (dias > 365) {
            throw new IllegalArgumentException("O periodo maximo de locacao pelo site e de 365 dias!");
        }

        Veiculo veiculo = exigirVeiculoDisponivel(travarVeiculo(veiculoRepository.buscarParaAtualizar(req.veiculoId())));

        Locacao nova = new Locacao();
        nova.setDataInicio(req.dataInicio());
        nova.setDataFim(req.dataFim());
        nova.setValorTotal(veiculo.getValorDiaria() * dias);
        nova.setCliente(cliente);
        return new LocacaoResponse(abrirLocacao(nova, veiculo));
    }

    // ------------------------------------------------------------------ apoio

    private Locacao abrirLocacao(Locacao nova, Veiculo veiculo) {
        nova.setVeiculo(veiculo);
        // a locacao pertence a mesma empresa do veiculo alugado
        nova.setEmpresa(veiculo.getEmpresa());
        nova.setStatus(EnumStatusLocacao.EM_ANDAMENTO);

        veiculo.setStatus(EnumStatusVeiculo.ALUGADO);
        veiculoRepository.save(veiculo);

        return locacaoRepository.save(nova);
    }

    /**
     * Busca o veiculo com trava (FOR UPDATE) e RELE o estado do banco: se o veiculo ja tinha sido carregado
     * nesta requisicao (cache do Hibernate), sem o refresh a checagem de disponibilidade usaria o status velho
     * e duas locacoes simultaneas do mesmo carro passariam.
     */
    private Optional<Veiculo> travarVeiculo(Optional<Veiculo> veiculo) {
        veiculo.ifPresent(em::refresh);
        return veiculo;
    }

    private Optional<Veiculo> travarVeiculoDaEmpresa(Long veiculoId, Long empresaId) {
        return travarVeiculo(veiculoRepository.buscarParaAtualizar(veiculoId, empresaId));
    }

    private void liberarVeiculo(Long veiculoId, Long empresaId) {
        if (veiculoId == null) {
            return;
        }
        travarVeiculoDaEmpresa(veiculoId, empresaId).ifPresent(v -> {
            if (v.getStatus() == EnumStatusVeiculo.ALUGADO) {
                v.setStatus(EnumStatusVeiculo.DISPONIVEL);
                veiculoRepository.save(v);
            }
        });
    }

    private Veiculo exigirVeiculoDisponivel(Optional<Veiculo> encontrado) {
        Veiculo veiculo = encontrado.orElseThrow(() -> new IllegalArgumentException("Veiculo nao encontrado!"));

        if (veiculo.getStatus() != EnumStatusVeiculo.DISPONIVEL) {
            String motivo = veiculo.getStatus() == EnumStatusVeiculo.EM_MANUTENCAO ? "Em Manutencao" : "Alugado";
            throw new IllegalArgumentException("Veiculo indisponivel (" + motivo
                    + "): veiculos Em Manutencao ou Alugados nao podem ser selecionados para novas locacoes!");
        }
        if (veiculoService.revisaoPendente(veiculo)) {
            throw new IllegalArgumentException("Veiculo com revisao pendente (" + (veiculo.getQuilometragem() - veiculo.getKmUltimaRevisao())
                    + " km desde a ultima revisao, limite " + veiculoService.getLimiteRevisaoKm() + " km): registre a revisao antes de alugar!");
        }
        return veiculo;
    }

    private void copiarDados(LocacaoRequest origem, Locacao destino) {
        destino.setDataInicio(origem.dataInicio());
        destino.setDataFim(origem.dataFim());
        destino.setValorTotal(origem.valorTotal());
    }

    private void validarDados(LocacaoRequest r) {
        if (r == null || r.dataInicio() == null || r.dataFim() == null) {
            throw new IllegalArgumentException("Informe a data de inicio e a data de fim!");
        }
        if (r.dataFim().isBefore(r.dataInicio())) {
            throw new IllegalArgumentException("A data de fim nao pode ser anterior a data de inicio!");
        }
        if (r.valorTotal() == null || r.valorTotal() < 0) {
            throw new IllegalArgumentException("Informe um valor total valido!");
        }
        if (r.cliente() == null || r.veiculo() == null) {
            throw new IllegalArgumentException("Selecione o cliente e o veiculo!");
        }
    }
}
