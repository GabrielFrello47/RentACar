package br.com.senac.rentacar.application.services;

import br.com.senac.rentacar.application.ports.IRecuperarSenhaService;
import br.com.senac.rentacar.application.ports.EnviadorEmail;
import br.com.senac.rentacar.domain.entities.EnumStatusUsuario;
import br.com.senac.rentacar.domain.entities.TokenRecuperacaoSenha;
import br.com.senac.rentacar.domain.repository.TokenRecuperacaoSenhaRepository;
import br.com.senac.rentacar.domain.repository.TokenRepository;
import br.com.senac.rentacar.domain.repository.UsuarioRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Caso de uso "esqueci minha senha" (integracao externa: e-mail).
 * Depende da PORTA EnviadorEmail, nao de SMTP: quem entrega o e-mail e um adaptador da infraestrutura.
 */
@Service
public class RecuperarSenhaService implements IRecuperarSenhaService {

    private static final Logger log = LoggerFactory.getLogger(RecuperarSenhaService.class);

    private static final String MENSAGEM_LINK_INVALIDO = "Link invalido ou expirado! Solicite a recuperacao novamente.";

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private TokenRecuperacaoSenhaRepository tokenRecuperacaoRepository;

    @Autowired
    private TokenRepository tokenRepository;

    @Autowired
    private EnviadorEmail enviadorEmail;

    // endereco do front, usado para montar o link enviado por e-mail
    @Value("${app.front-url:http://localhost:3000}")
    private String frontUrl;

    @Value("${app.recuperacao-senha.minutos:30}")
    private long minutosValidade;

    /**
     * Gera o token e envia o link por e-mail. Nao informa se o e-mail existe ou nao
     * (a resposta da API e sempre a mesma), para ninguem descobrir quem tem cadastro.
     */
    @Transactional
    @Override
    public void solicitar(String email) {
        if (email == null || email.isBlank()) {
            return;
        }
        usuarioRepository.findFirstByEmailIgnoreCase(email.trim())
                .filter(u -> u.getStatus() == EnumStatusUsuario.ATIVO)
                .ifPresent(usuario -> {
                    // UUID aleatorio de uso unico, valido por poucos minutos
                    String token = UUID.randomUUID().toString();
                    tokenRecuperacaoRepository.save(new TokenRecuperacaoSenha(token, usuario,
                            LocalDateTime.now().plusMinutes(minutosValidade)));

                    String link = frontUrl + "/redefinir-senha?token=" + token;
                    String corpo = "Ola, " + usuario.getNome() + "!\n\n"
                            + "Recebemos um pedido para redefinir a senha da sua conta no RentACar.\n"
                            + "Clique no link abaixo (valido por " + minutosValidade + " minutos):\n\n"
                            + link + "\n\n"
                            + "Se voce nao fez esse pedido, ignore este e-mail.";
                    try {
                        enviadorEmail.enviar(usuario.getEmail(), "RentACar - recuperacao de senha", corpo);
                    } catch (RuntimeException e) {
                        // nao quebra a requisicao (e nao revela se o e-mail existe), mas deixa o motivo no log
                        log.error("Falha ao enviar o e-mail de recuperacao de senha: {}", e.getMessage(), e);
                    }
                });
    }

    /** Troca a senha usando o token recebido por e-mail. Lanca IllegalArgumentException se algo estiver invalido. */
    @Transactional
    @Override
    public void redefinir(String token, String novaSenha) {
        if (novaSenha == null || novaSenha.length() < 6) {
            throw new IllegalArgumentException("A senha deve ter pelo menos 6 caracteres!");
        }
        if (token == null || token.isBlank()) {
            throw new IllegalArgumentException(MENSAGEM_LINK_INVALIDO);
        }
        TokenRecuperacaoSenha registro = tokenRecuperacaoRepository.findByToken(token.trim())
                .filter(TokenRecuperacaoSenha::valido)
                .orElseThrow(() -> new IllegalArgumentException(MENSAGEM_LINK_INVALIDO));

        var usuario = registro.getUsuario();
        usuario.setSenha(novaSenha);
        usuarioRepository.save(usuario);

        registro.setUsado(true);
        tokenRecuperacaoRepository.save(registro);

        // quem estava logado com a senha antiga perde a sessao
        tokenRepository.deleteByUsuario(usuario);
    }
}
