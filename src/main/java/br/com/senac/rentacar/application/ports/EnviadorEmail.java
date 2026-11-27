package br.com.senac.rentacar.application.ports;

/**
 * PORTA (Inversao de Dependencia): a camada de aplicacao diz O QUE precisa (enviar um e-mail)
 * sem saber COMO isso e feito. A implementacao (adaptador) fica na infraestrutura.
 */
public interface EnviadorEmail {

    void enviar(String destino, String assunto, String corpo);
}
