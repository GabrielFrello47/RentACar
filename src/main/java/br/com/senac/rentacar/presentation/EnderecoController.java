package br.com.senac.rentacar.presentation;

import br.com.senac.rentacar.application.ports.IEnderecoService;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/endereco")
public class EnderecoController {

    @Autowired
    private IEnderecoService enderecoService;

    @GetMapping("/{cep}")
    @Operation(summary = "Buscar endereco pelo CEP", description = "Consulta a API externa do ViaCEP e devolve o endereco.")
    public ResponseEntity<?> buscarEndereco(@PathVariable String cep) {
        try {
            return ResponseEntity.ok(enderecoService.buscarEndereco(cep));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.BAD_GATEWAY).body(e.getMessage());
        }
    }
}
