package br.com.senac.rentacar.presentation;

import br.com.senac.rentacar.application.DTOs.DevolucaoRequest;
import br.com.senac.rentacar.application.DTOs.DevolucaoResponse;
import br.com.senac.rentacar.application.DTOs.LocacaoRequest;
import br.com.senac.rentacar.application.DTOs.LocacaoResponse;
import br.com.senac.rentacar.application.services.LocacaoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/locacoes")
@Tag(name = "Locacoes", description = "Grupo de APIs responsavel por controlar a estrutura de locacoes do sistema")
public class LocacaoController {

    @Autowired
    private LocacaoService locacaoService;

    @GetMapping
    @Operation(summary = "Metodo de listagem de locacoes", description = "Lista as locacoes da empresa do usuario logado!")
    public ResponseEntity<List<LocacaoResponse>> listarTodos(){

        return ResponseEntity.ok(locacaoService.listar());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Metodo de busca de locacao por id", description = "Metodo responsavel por buscar uma locacao especifica atraves do seu id! Locacao de outra empresa devolve 404.")
    public ResponseEntity<LocacaoResponse> buscarPorId(@PathVariable Long id){

        LocacaoResponse locacao = locacaoService.buscar(id);
        if(locacao != null){
            return ResponseEntity.ok(locacao);
        }

        return ResponseEntity.notFound().build();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Metodo de criar de locacoes",
            description = "Cria a locacao. Veiculos Em Manutencao ou Alugados sao recusados (400).")
    public ResponseEntity<?> criar(@RequestBody LocacaoRequest locacao){

        try {
            return ResponseEntity.ok(locacaoService.criar(locacao));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PutMapping("/{id}")
    @Operation(summary = "Metodo de atualizacao de locacoes", description = "Metodo responsavel por atualizar os dados de uma locacao existente!")
    public ResponseEntity<?> atualizar(@PathVariable Long id, @RequestBody LocacaoRequest locacao) {

        try {
            LocacaoResponse atualizada = locacaoService.atualizar(id, locacao);
            if (atualizada == null) {
                return ResponseEntity.notFound().build();
            }
            return ResponseEntity.ok().build();
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PatchMapping("/{id}/devolucao")
    @Operation(summary = "Registrar devolucao",
            description = "Finaliza a locacao, libera o veiculo e atualiza a quilometragem. "
                    + "Se o veiculo passou do limite de km desde a ultima revisao, devolve alertaRevisao=true.")
    public ResponseEntity<?> devolver(@PathVariable Long id, @RequestBody DevolucaoRequest request) {

        try {
            DevolucaoResponse resposta = locacaoService.devolver(id, request.quilometragemFinal());
            if (resposta == null) {
                return ResponseEntity.notFound().build();
            }
            return ResponseEntity.ok(resposta);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Metodo de exclusao de locacoes", description = "Metodo responsavel por excluir uma locacao existente!")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        if (!locacaoService.excluir(id)) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok().build();
    }

}
