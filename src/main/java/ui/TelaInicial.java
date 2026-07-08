package ui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

/**
 * Ecrã inicial (hub) do SmartCity. A partir daqui, qualquer pessoa escolhe como quer entrar:
 *  - Funcionário/Administrador (login interno, já existente)
 *  - Cidadão com conta (login)
 *  - Cidadão sem conta (registo)
 *  - Visitante, sem qualquer login (apenas consulta pública)
 */
public class TelaInicial {

    public TelaInicial(Stage palco) {
        Label titulo = new Label("SmartCity");
        titulo.setStyle("-fx-font-size: 36px; -fx-font-weight: bold;");
        Label subtitulo = new Label("Sistema Inteligente de Gestão Municipal");
        subtitulo.setStyle("-fx-font-style: italic; -fx-text-fill: #555;");

        Button botaoCidadaoEntrar = new Button("Sou Cidadão — Entrar na minha conta");
        Button botaoCidadaoRegistar = new Button("Sou Cidadão — Criar conta (registo)");
        Button botaoVisitante = new Button("Continuar sem conta (Visitante)");
        Button botaoFuncionario = new Button("Acesso de Funcionário / Administrador");

        for (Button b : new Button[]{botaoCidadaoEntrar, botaoCidadaoRegistar, botaoVisitante, botaoFuncionario}) {
            b.setMaxWidth(320);
            b.setMinHeight(38);
        }

        botaoCidadaoEntrar.setStyle("-fx-background-color: #1c3d5a; -fx-text-fill: white; -fx-font-weight: bold;");
        botaoCidadaoRegistar.setStyle("-fx-background-color: #2c6e49; -fx-text-fill: white;");
        botaoVisitante.setStyle("-fx-background-color: #6c757d; -fx-text-fill: white;");
        botaoFuncionario.setStyle("-fx-background-color: transparent; -fx-border-color: #999; -fx-text-fill: #333;");

        botaoCidadaoEntrar.setOnAction(e -> new CidadaoLoginView(palco));
        botaoCidadaoRegistar.setOnAction(e -> new CidadaoRegistoView(palco));
        botaoVisitante.setOnAction(e -> new PainelPortalPublico(palco));
        botaoFuncionario.setOnAction(e -> new LoginView(palco, () -> new MainView(palco, () -> new TelaInicial(palco))));

        Label rodape = new Label("Beira — Sofala, Moçambique");
        rodape.setStyle("-fx-text-fill: #999; -fx-font-size: 11px;");

        VBox raiz = new VBox(14, titulo, subtitulo, new Label(" "),
                botaoCidadaoEntrar, botaoCidadaoRegistar, botaoVisitante, new Label(" "), botaoFuncionario,
                new Label(" "), rodape);
        raiz.setAlignment(Pos.CENTER);
        raiz.setPadding(new Insets(40));

        palco.setScene(new Scene(raiz, 500, 560));
        palco.setTitle("SmartCity — Bem-vindo(a)");
        palco.show();
    }
}
