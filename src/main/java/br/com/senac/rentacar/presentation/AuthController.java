package br.com.senac.rentacar.presentation;

import br.com.senac.rentacar.application.DTOs.CadastroClienteRequest;
import br.com.senac.rentacar.application.DTOs.EsqueciSenhaRequest;
import br.com.senac.rentacar.application.DTOs.LoginRequest;
import br.com.senac.rentacar.application.DTOs.RedefinirSenhaRequest;
import br.com.senac.rentacar.application.services.RecuperarSenhaService;
import br.com.senac.rentacar.application.services.UsuarioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/auth")
@Tag(name = "Autenticação controller",description = "Controller responsavel pela autencicação da aplicação!")
public class AuthController {

    @Autowired
    private UsuarioService usuarioService;

    @Autowired
    private RecuperarSenhaService recuperarSenhaService;

    @PostMapping("/login")
    @Operation(summary = "Login", description = "Método responsavel por efetuar o login do usuário!")
    public ResponseEntity<?> login(@RequestBody LoginRequest resquest) {

        var resultadoAutenticacaoRetornoToken = usuarioService.validarUsuarioAutenticadoRetornaToken(resquest);

        if (resultadoAutenticacaoRetornoToken != null) {
            return ResponseEntity.ok(resultadoAutenticacaoRetornoToken);
        }
        return ResponseEntity.badRequest().body("Usuário ou senha Invalido!");

    }

    @PostMapping("/cadastro")
    @Operation(summary = "Cadastro de cliente", description = "Auto-cadastro publico do cliente (role ROLE_CLIENTE).")
    public ResponseEntity<?> cadastrar(@RequestBody CadastroClienteRequest request) {
        try {
            return ResponseEntity.ok(usuarioService.cadastrarCliente(request));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PostMapping("/esqueci-senha")
    @Operation(summary = "Esqueci minha senha",
            description = "Envia por e-mail um link (valido por poucos minutos) para redefinir a senha. A resposta e sempre a mesma, exista ou nao o e-mail.")
    public ResponseEntity<String> esqueciSenha(@RequestBody EsqueciSenhaRequest request) {
        recuperarSenhaService.solicitar(request == null ? null : request.email());
        return ResponseEntity.ok("Se o e-mail estiver cadastrado, enviamos um link para redefinir a senha.");
    }

    @PostMapping("/redefinir-senha")
    @Operation(summary = "Redefinir senha", description = "Troca a senha usando o token recebido por e-mail (uso unico).")
    public ResponseEntity<String> redefinirSenha(@RequestBody RedefinirSenhaRequest request) {
        try {
            if (request == null) {
                return ResponseEntity.badRequest().body("Informe o token e a nova senha!");
            }
            recuperarSenhaService.redefinir(request.token(), request.novaSenha());
            return ResponseEntity.ok("Senha redefinida com sucesso!");
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}
