package br.com.senac.rentacar.presentation;

import br.com.senac.rentacar.application.DTOs.ClienteRequest;
import br.com.senac.rentacar.application.DTOs.ClienteResponse;
import br.com.senac.rentacar.application.services.ClienteService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/clientes")
@Tag(name = "Clientes", description = "Grupo de APIs responsavel por controlar a estrutura de clientes do sistema")
public class ClienteController {

    @Autowired
    private ClienteService clienteService;

    @GetMapping
    @Operation(summary = "Metodo de listagem de clientes", description = "Lista os clientes da empresa do usuario logado!")
    public ResponseEntity<List<ClienteResponse>> listarTodos(){

        return ResponseEntity.ok(clienteService.listar());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Metodo de busca de cliente por id", description = "Metodo responsavel por buscar um cliente especifico atraves do seu id!")
    public ResponseEntity<ClienteResponse> buscarPorId(@PathVariable Long id){

        ClienteResponse cliente = clienteService.buscar(id);
        if(cliente != null){
            return ResponseEntity.ok(cliente);
        }

        return ResponseEntity.notFound().build();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Metodo de criar de clientes", description = "Metodo responsavel de criação de novos clientes!")
    public ResponseEntity<?> criar(@RequestBody ClienteRequest cliente){

        try {
            return ResponseEntity.ok(clienteService.criar(cliente));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PutMapping("/{id}")
    @Operation(summary = "Metodo de atualizacao de clientes", description = "Metodo responsavel por atualizar os dados de um cliente existente!")
    public ResponseEntity<?> atualizar(@PathVariable Long id, @RequestBody ClienteRequest cliente) {

        try {
            if (clienteService.atualizar(id, cliente) == null) {
                return ResponseEntity.notFound().build();
            }
            return ResponseEntity.ok().build();
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Metodo de exclusao de clientes", description = "Metodo responsavel por excluir um cliente existente!")
    public ResponseEntity<?> excluir(@PathVariable Long id) {
        try {
            if (!clienteService.excluir(id)) {
                return ResponseEntity.notFound().build();
            }
            return ResponseEntity.ok().build();
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

}
