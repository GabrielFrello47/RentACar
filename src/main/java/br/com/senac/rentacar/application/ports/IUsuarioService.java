package br.com.senac.rentacar.application.ports;

import br.com.senac.rentacar.application.DTOs.*;
import br.com.senac.rentacar.domain.entities.EnumStatusUsuario;

import java.util.List;

/**
 * PORTA (Inversao de Dependencia): caso de uso de usuarios: login, cadastro da empresa/admin, atendentes e clientes.
 * Quem chama (controller / filtro) conhece so esta interface; a implementacao e o UsuarioService.
 */
public interface IUsuarioService {

    LoginResponse validarUsuarioAutenticadoRetornaToken(LoginRequest resquest);

    List<UsuarioResponse> listarTodosUsuariosTable();

    CriarAdminResponse criarAdmin(CriarAdminRequest criarAdminRequest);

    UsuarioResponse cadastrarCliente(CadastroClienteRequest req);

    UsuarioLogado getUsuarioLogado();

    UsuarioResponse salvarUsuario(UsuarioRequest usuario, Long id);

    UsuarioResponse buscarPorId(Long id);

    UsuarioResponse buscarUsuarioLogado();

    boolean atualizarStatus(EnumStatusUsuario status, Long id);
}
