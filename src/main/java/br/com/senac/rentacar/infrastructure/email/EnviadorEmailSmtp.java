package br.com.senac.rentacar.infrastructure.email;

import br.com.senac.rentacar.application.ports.EnviadorEmail;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Component;

/**
 * ADAPTADOR da porta EnviadorEmail: envia de verdade por SMTP (Gmail, Mailtrap, etc.).
 * Ativado com rentacar.email.modo=smtp e as propriedades spring.mail.* preenchidas.
 */
@Component
@ConditionalOnProperty(name = "rentacar.email.modo", havingValue = "smtp")
public class EnviadorEmailSmtp implements EnviadorEmail {

    private final JavaMailSender mailSender;

    // remetente: por padrao o proprio usuario do SMTP (o Gmail exige que seja o mesmo)
    @Value("${rentacar.email.remetente:${spring.mail.username:}}")
    private String remetente;

    public EnviadorEmailSmtp(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    @Override
    public void enviar(String destino, String assunto, String corpo) {
        SimpleMailMessage mensagem = new SimpleMailMessage();
        if (remetente != null && !remetente.isBlank()) {
            mensagem.setFrom(remetente);
        }
        mensagem.setTo(destino);
        mensagem.setSubject(assunto);
        mensagem.setText(corpo);
        mailSender.send(mensagem);
    }
}
