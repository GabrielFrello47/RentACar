package br.com.senac.rentacar.infrastructure.external;

import br.com.senac.rentacar.application.DTOs.EnderecoResponse;
import br.com.senac.rentacar.application.ports.IViaCepExternalRepository;
import br.com.senac.rentacar.infrastructure.dto.ViaCepResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

/**
 * ADAPTADOR da porta IViaCepExternalRepository: chama a API publica do ViaCEP
 * (https://viacep.com.br/ws/{cep}/json/) e converte a resposta para o DTO da aplicacao.
 */
@Component
public class ViaCepExternalRepository implements IViaCepExternalRepository {

    private final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10)).build();
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public EnderecoResponse buscarEnderecoViaCepPorCep(String cep) {
        String somenteNumeros = cep == null ? "" : cep.replaceAll("[^0-9]", "");
        if (somenteNumeros.length() != 8) {
            throw new IllegalArgumentException("CEP invalido! Informe os 8 numeros.");
        }

        var url = "https://viacep.com.br/ws/" + somenteNumeros + "/json/";
        ViaCepResponse viaCepResponse;
        try {
            HttpRequest request = HttpRequest.newBuilder().uri(URI.create(url)).GET().build();
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() != 200) {
                throw new IllegalStateException("Erro ao consultar CEP!");
            }
            viaCepResponse = objectMapper.readValue(response.body(), ViaCepResponse.class);
        } catch (IllegalStateException e) {
            throw e;
        } catch (Exception e) {
            throw new IllegalStateException("Nao foi possivel consultar o ViaCEP!", e);
        }

        // o ViaCEP responde 200 com {"erro": true} quando o CEP nao existe
        if (viaCepResponse.getErro() != null && viaCepResponse.getErro()) {
            throw new IllegalArgumentException("CEP nao encontrado!");
        }

        return new EnderecoResponse(viaCepResponse.getCep(),
                viaCepResponse.getLogradouro(),
                viaCepResponse.getBairro(),
                viaCepResponse.getLocalidade(),
                viaCepResponse.getUf());
    }
}
