package br.com.senac.rentacar.presentation;

import br.com.senac.rentacar.application.DTOs.AlugarRequest;
import br.com.senac.rentacar.application.services.LocacaoService;
import br.com.senac.rentacar.application.services.UsuarioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/** Area do cliente logado (ROLE_CLIENTE): pedir uma locacao e ver as proprias. */
@RestController
@RequestMapping("/minhas-locacoes")
@Tag(name = "Minhas locacoes", description = "Locacoes do proprio cliente logado (ROLE_CLIENTE).")
public class MinhasLocacoesController {

    @Autowired
    private UsuarioService usuarioService;

    @Autowired
    private LocacaoService locacaoService;

    @GetMapping
    @Operation(summary = "Listar as minhas locacoes")
    public ResponseEntity<?> listar() {
        return ResponseEntity.ok(locacaoService.listarDoCliente(usuarioService.getUsuarioLogado().email()));
    }

    @PostMapping
    @Operation(summary = "Alugar um veiculo",
            description = "O valor e calculado pelo servidor (diaria x dias). A regra de veiculo indisponivel continua valendo.")
    public ResponseEntity<?> alugar(@RequestBody AlugarRequest req) {
        try {
            return ResponseEntity.ok(locacaoService.alugarComoCliente(usuarioService.getUsuarioLogado().email(), req));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}
