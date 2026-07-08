package ui;

import core.Auditoria;
import core.RepositorioFicheiro;
import core.Sessao;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import model.Cidadao;
import model.Perfil;
import model.Utilizador;

public class CidadaoRegistoView {

    private final RepositorioFicheiro<Utilizador> repositorioUtilizadores =
            new RepositorioFicheiro<>("utilizadores.txt", Utilizador::paraLinha, Utilizador::fromLinha);
    private final RepositorioFicheiro<Cidadao> repositorioCidadaos =
            new RepositorioFicheiro<>("cidadaos.txt", Cidadao::paraLinha, Cidadao::fromLinha);

    public CidadaoRegistoView(Stage palco) {
        Label titulo = new Label("Criar Conta de Cidadão");
        titulo.setStyle("-fx-font-size: 24px; -fx-font-weight: bold;");

        TextField campoNome = new TextField();
        campoNome.setPromptText("Nome completo");
        TextField campoNuit = new TextField();
        campoNuit.setPromptText("NUIT");
        TextField campoBi = new TextField();
        campoBi.setPromptText("BI / Cartão de Cidadão");
        TextField campoTelefone = new TextField();
        campoTelefone.setPromptText("Telefone");
        TextField campoBairro = new TextField();
        campoBairro.setPromptText("Bairro");
        TextField campoEmail = new TextField();
        campoEmail.setPromptText("Email");
        TextField campoUsername = new TextField();
        campoUsername.setPromptText("Nome de utilizador (login)");
        PasswordField campoSenha = new PasswordField();
        campoSenha.setPromptText("Senha");
        PasswordField campoConfirmarSenha = new PasswordField();
        campoConfirmarSenha.setPromptText("Confirmar senha");

        Label mensagem = new Label();
        mensagem.setStyle("-fx-text-fill: #b00020;");
        mensagem.setWrapText(true);
        mensagem.setMaxWidth(360);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.addRow(0, new Label("Nome:"), campoNome);
        grid.addRow(1, new Label("NUIT:"), campoNuit);
        grid.addRow(2, new Label("BI:"), campoBi);
        grid.addRow(3, new Label("Telefone:"), campoTelefone);
        grid.addRow(4, new Label("Bairro:"), campoBairro);
        grid.addRow(5, new Label("Email:"), campoEmail);
        grid.addRow(6, new Label("Utilizador:"), campoUsername);
        grid.addRow(7, new Label("Senha:"), campoSenha);
        grid.addRow(8, new Label("Confirmar Senha:"), campoConfirmarSenha);

        Button botaoRegistar = new Button("Criar Conta");
        botaoRegistar.setStyle("-fx-background-color: #2c6e49; -fx-text-fill: white;");
        botaoRegistar.setDefaultButton(true);

        Button botaoVoltar = new Button("‹ Voltar ao ecrã inicial");
        botaoVoltar.setStyle("-fx-background-color: transparent; -fx-text-fill: #555;");
        botaoVoltar.setOnAction(e -> new TelaInicial(palco));

        botaoRegistar.setOnAction(e -> {
            String erro = validar(campoNome, campoUsername, campoSenha, campoConfirmarSenha);
            if (erro != null) {
                mensagem.setText(erro);
                return;
            }
            boolean usernameOcupado = repositorioUtilizadores.listarTodos().stream()
                    .anyMatch(u -> u.getUsername().equalsIgnoreCase(campoUsername.getText().trim()));
            if (usernameOcupado) {
                mensagem.setText("Esse nome de utilizador já está em uso. Escolha outro.");
                return;
            }

            int idCidadao = repositorioCidadaos.proximoId(Cidadao::getId);
            Cidadao novoCidadao = new Cidadao(idCidadao, campoNome.getText(), campoNuit.getText(), campoBi.getText(),
                    campoTelefone.getText(), campoBairro.getText(), campoEmail.getText());
            repositorioCidadaos.adicionar(novoCidadao);

            int idUtilizador = repositorioUtilizadores.proximoId(Utilizador::getId);
            Utilizador novoUtilizador = new Utilizador(idUtilizador, campoNome.getText(), campoUsername.getText(),
                    Utilizador.gerarHash(campoSenha.getText()), Perfil.CIDADAO, true);
            repositorioUtilizadores.adicionar(novoUtilizador);

            Auditoria.registar("REGISTO_CIDADAO", "Novo cidadão registado: " + novoUtilizador.getUsername());

            Sessao.getInstancia().iniciarSessao(novoUtilizador);
            new PainelPortalCidadao(palco, () -> new TelaInicial(palco));
        });

        VBox raiz = new VBox(15, titulo, grid, mensagem, botaoRegistar, botaoVoltar);
        raiz.setAlignment(Pos.CENTER);
        raiz.setPadding(new Insets(30));

        palco.setScene(new Scene(raiz, 520, 620));
        palco.setTitle("SmartCity — Registo de Cidadão");
        palco.show();
    }

    private String validar(TextField nome, TextField username, PasswordField senha, PasswordField confirmar) {
        if (nome.getText().isBlank() || username.getText().isBlank()) {
            return "Nome e nome de utilizador são obrigatórios.";
        }
        if (senha.getText().isBlank() || senha.getText().length() < 4) {
            return "A senha deve ter pelo menos 4 caracteres.";
        }
        if (!senha.getText().equals(confirmar.getText())) {
            return "As senhas não coincidem.";
        }
        return null;
    }
}
