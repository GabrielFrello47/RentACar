package br.com.senac.rentacar.infrastructure.email;

import br.com.senac.rentacar.application.ports.EnviadorEmail;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * ADAPTADOR de desenvolvimento: nao envia nada, so mostra o e-mail no console da API.
 * E o padrao enquanto o SMTP nao estiver configurado (rentacar.email.modo=log).
 */
@Component
@ConditionalOnProperty(name = "rentacar.email.modo", havingValue = "log", matchIfMissing = true)
public class EnviadorEmailLog implements EnviadorEmail {

    private static final Logger log = LoggerFactory.getLogger(EnviadorEmailLog.class);

    @Override
    public void enviar(String destino, String assunto, String corpo) {
        log.info("[E-MAIL SIMULADO] para={} assunto={}\n{}", destino, assunto, corpo);
    }
}
