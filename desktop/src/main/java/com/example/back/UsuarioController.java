package com.example.back;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.io.IOException;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;

public class UsuarioController {


    @FXML
    private TextField txtNome;

    @FXML
    private TextField txtCpf;

    @FXML
    private TextField txtEmail;

    @FXML
    private PasswordField txtSenha;

    // dados da empresa (locadora): o 1o admin e criado junto com a empresa dele
    @FXML
    private TextField txtRazaoSocial;

    @FXML
    private TextField txtNomeFantasia;

    @FXML
    private TextField txtCnpj;

    @FXML
    public void salvarUsuario(ActionEvent event) throws Exception {

        // Validar Dados
        if (txtRazaoSocial.getText().isBlank() || txtCnpj.getText().isBlank()
                || txtNome.getText().isBlank() || txtCpf.getText().isBlank()
                || txtEmail.getText().isBlank() || txtSenha.getText().isBlank()) {
            showMessage(Alert.AlertType.ERROR, "Preencha todos os campos!");
            return;
        }

        // Cria a empresa e o usuario com role ADMIN dela (a API confere a secretKey)
        String jsonRequest = String.format("{\n" +
                        "  \"nome\": \"%s\",\n" +
                        "  \"email\": \"%s\",\n" +
                        "  \"senha\": \"%s\",\n" +
                        "  \"cpf\": \"%s\",\n" +
                        "  \"secretKey\": \"%s\",\n" +
                        "  \"razaoSocial\": \"%s\",\n" +
                        "  \"nomeFantasia\": \"%s\",\n" +
                        "  \"cnpj\": \"%s\"\n" +
                        "}", txtNome.getText(),
                txtEmail.getText(),
                txtSenha.getText(),
                txtCpf.getText(),
                LoginController.KEY,
                txtRazaoSocial.getText(),
                txtNomeFantasia.getText(),
                txtCnpj.getText());

        int respostaApi;
        try {
            respostaApi = executaMetodoAPI("http://localhost:8080/usuarios/admin", jsonRequest, "POST");
        } catch (IOException e) {
            showMessage(Alert.AlertType.ERROR, "Nao foi possivel conectar a API (localhost:8080). Ela esta rodando?");
            return;
        }

        if (respostaApi == 200) {
            showMessage(Alert.AlertType.INFORMATION, "Empresa e administrador salvos com sucesso!");
            voltar(event);

        } else if (respostaApi == 403) {
            showMessage(Alert.AlertType.ERROR, "Chave invalida! (confira spring.secret na API)");
        } else {
            showMessage(Alert.AlertType.ERROR, "Erro ao salvar! Confira os dados (CNPJ, CPF ou e-mail ja cadastrado?) (codigo " + respostaApi + ")");
        }

    }


    @FXML
    public void voltar(ActionEvent event) throws IOException {
        FXMLLoader loader =
                new FXMLLoader(getClass().getResource("/com/example/back/menu-view.fxml"));

        Scene scene = new Scene(loader.load());
        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        stage.setScene(scene);

    }

    private int executaMetodoAPI(String url, String json, String protocoloHttp)
            throws Exception {

        URL urlAPI = new URL(url);
        HttpURLConnection connection = (HttpURLConnection) urlAPI.openConnection();
        connection.setRequestMethod(protocoloHttp);
        connection.setDoOutput(true);

        if (!json.isEmpty()) {
            connection.setRequestProperty("Content-Type", "application/json; charset=UTF-8");

            try (OutputStream os = connection.getOutputStream()) {
                os.write(json.getBytes("UTF-8"));
            }

        }

        return connection.getResponseCode();

    }

    private void showMessage(Alert.AlertType type, String msg) {
        Alert alerta = new Alert(type);
        alerta.setTitle("Mensagem do Sistema!");
        alerta.setHeaderText(null);
        alerta.setContentText(msg);
        alerta.showAndWait();
    }

}
