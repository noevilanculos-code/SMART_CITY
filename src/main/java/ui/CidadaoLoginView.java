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
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import model.Perfil;
import model.Utilizador;

import java.util.Optional;

public class CidadaoLoginView {

    private final RepositorioFicheiro<Utilizador> repositorio =
            new RepositorioFicheiro<>("utilizadores.txt", Utilizador::paraLinha, Utilizador::fromLinha);

    public CidadaoLoginView(Stage palco) {
        Label titulo = new Label("Área do Cidadão");
        titulo.setStyle("-fx-font-size: 28px; -fx-font-weight: bold;");
        Label subtitulo = new Label("Entre com a sua conta de cidadão");
        subtitulo.setStyle("-fx-font-style: italic; -fx-text-fill: #555;");

        TextField campoUsername = new TextField();
        campoUsername.setPromptText("Nome de utilizador");
        campoUsername.setMaxWidth(260);

        PasswordField campoSenha = new PasswordField();
        campoSenha.setPromptText("Senha");
        campoSenha.setMaxWidth(260);

        Label mensagemErro = new Label();
        mensagemErro.setStyle("-fx-text-fill: #b00020;");

        Button botaoEntrar = new Button("Entrar");
        botaoEntrar.setDefaultButton(true);
        botaoEntrar.setMaxWidth(260);
        botaoEntrar.setStyle("-fx-background-color: #1c3d5a; -fx-text-fill: white;");

        Button botaoIrRegisto = new Button("Ainda não tenho conta — Registar-me");
        botaoIrRegisto.setStyle("-fx-background-color: transparent; -fx-text-fill: #2c6e49;");
        botaoIrRegisto.setOnAction(e -> new CidadaoRegistoView(palco));

        Button botaoVoltar = new Button("‹ Voltar ao ecrã inicial");
        botaoVoltar.setStyle("-fx-background-color: transparent; -fx-text-fill: #555;");
        botaoVoltar.setOnAction(e -> new TelaInicial(palco));

        botaoEntrar.setOnAction(e -> {
            Optional<Utilizador> encontrado = repositorio.listarTodos().stream()
                    .filter(u -> u.getUsername().equalsIgnoreCase(campoUsername.getText().trim()))
                    .findFirst();

            if (encontrado.isEmpty() || !encontrado.get().verificarSenha(campoSenha.getText())) {
                mensagemErro.setText("Utilizador ou senha inválidos.");
                return;
            }
            if (encontrado.get().getPerfil() != Perfil.CIDADAO) {
                mensagemErro.setText("Esta conta não é de Cidadão. Utilize o \"Acesso de Funcionário/Administrador\".");
                return;
            }
            if (!encontrado.get().isActivo()) {
                mensagemErro.setText("A sua conta está inactiva. Contacte a autarquia.");
                return;
            }
            Sessao.getInstancia().iniciarSessao(encontrado.get());
            Auditoria.registar("LOGIN_CIDADAO", "Início de sessão do cidadão " + encontrado.get().getUsername());
            new PainelPortalCidadao(palco, () -> new TelaInicial(palco));
        });

        VBox raiz = new VBox(12, titulo, subtitulo, new Label(" "), campoUsername, campoSenha, botaoEntrar,
                mensagemErro, botaoIrRegisto, botaoVoltar);
        raiz.setAlignment(Pos.CENTER);
        raiz.setPadding(new Insets(40));

        palco.setScene(new Scene(raiz, 480, 460));
        palco.setTitle("SmartCity — Entrar como Cidadão");
        palco.show();
    }
}
