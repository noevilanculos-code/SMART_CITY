package ui;

import core.Auditoria;
import core.RepositorioFicheiro;
import core.Sessao;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import model.Perfil;
import model.Utilizador;

import java.util.List;
import java.util.Optional;

public class LoginView {

    private final RepositorioFicheiro<Utilizador> repositorio =
            new RepositorioFicheiro<>("utilizadores.txt", Utilizador::paraLinha, Utilizador::fromLinha);

    public LoginView(Stage palco, Runnable aoAutenticarComSucesso) {
        garantirAdministradorPadrao();

        Label titulo = new Label("SmartCity");
        titulo.setStyle("-fx-font-size: 32px; -fx-font-weight: bold;");
        Label subtitulo = new Label("Acesso de Funcionário / Administrador");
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

        Label dica = new Label("Acesso inicial: admin / admin123");
        dica.setStyle("-fx-text-fill: #888; -fx-font-size: 11px;");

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
            if (encontrado.get().getPerfil() == Perfil.CIDADAO) {
                mensagemErro.setText("Esta conta é de Cidadão. Utilize a opção \"Entrar como Cidadão\" no ecrã inicial.");
                return;
            }
            if (!encontrado.get().isActivo()) {
                mensagemErro.setText("Este utilizador está inactivo. Contacte o administrador.");
                return;
            }
            Sessao.getInstancia().iniciarSessao(encontrado.get());
            Auditoria.registar("LOGIN", "Início de sessão de " + encontrado.get().getUsername());
            aoAutenticarComSucesso.run();
        });

        VBox raiz = new VBox(12, titulo, subtitulo, new Label(" "), campoUsername, campoSenha, botaoEntrar, mensagemErro, dica, botaoVoltar);
        raiz.setAlignment(Pos.CENTER);
        raiz.setPadding(new Insets(40));

        palco.setScene(new Scene(raiz, 480, 420));
        palco.setTitle("SmartCity — Iniciar Sessão");
        palco.show();
    }

    private void garantirAdministradorPadrao() {
        List<Utilizador> existentes = repositorio.listarTodos();
        boolean temAdmin = existentes.stream().anyMatch(u -> u.getPerfil() == Perfil.ADMIN);
        if (!temAdmin) {
            Utilizador admin = new Utilizador(1, "Administrador do Sistema", "admin",
                    Utilizador.gerarHash("admin123"), Perfil.ADMIN, true);
            repositorio.adicionar(admin);
        }
    }
}
