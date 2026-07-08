package ui;

import core.Auditoria;
import core.IATriagem;
import core.RepositorioFicheiro;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.control.ScrollPane;
import javafx.stage.Modality;
import javafx.stage.Stage;
import model.Reclamacao;

import java.time.LocalDate;

/**
 * Portal público, acessível sem login. Qualquer visitante pode consultar informação
 * municipal geral e reportar uma reclamação de forma anónima (ou identificando-se, se quiser).
 */
public class PainelPortalPublico {

    public PainelPortalPublico(Stage palco) {
        BorderPane raiz = new BorderPane();

        Label titulo = new Label("Portal Público — Visitante");
        titulo.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: white;");

        Button botaoReportar = new Button("Reportar uma Reclamação");
        botaoReportar.setStyle("-fx-background-color: #2c6e49; -fx-text-fill: white;");
        botaoReportar.setOnAction(e -> abrirFormularioReclamacaoAnonima(palco));

        Button botaoEntrarRegistar = new Button("Entrar / Criar conta de Cidadão");
        botaoEntrarRegistar.setStyle("-fx-background-color: #1c3d5a; -fx-text-fill: white;");
        botaoEntrarRegistar.setOnAction(e -> new TelaInicial(palco));

        Button botaoVoltar = new Button("‹ Voltar");
        botaoVoltar.setStyle("-fx-background-color: transparent; -fx-text-fill: white;");
        botaoVoltar.setOnAction(e -> new TelaInicial(palco));

        HBox barraSuperior = new HBox(15, titulo, botaoReportar, botaoEntrarRegistar, botaoVoltar);
        barraSuperior.setPadding(new Insets(10, 15, 10, 15));
        barraSuperior.setStyle("-fx-background-color: #1c3d5a;");
        HBox.setHgrow(titulo, javafx.scene.layout.Priority.ALWAYS);

        ScrollPane scroll = new ScrollPane(PainelInfoPublica.construir(true));
        scroll.setFitToWidth(true);

        raiz.setTop(barraSuperior);
        raiz.setCenter(scroll);

        palco.setScene(new Scene(raiz, 1000, 680));
        palco.setTitle("SmartCity — Portal Público");
        palco.show();
    }

    private void abrirFormularioReclamacaoAnonima(Stage palcoPrincipal) {
        Stage janela = new Stage();
        janela.initModality(Modality.APPLICATION_MODAL);
        janela.setTitle("Reportar Reclamação — Visitante");

        Label aviso = new Label("Pode reportar de forma totalmente anónima, ou indicar o seu nome se quiser ser contactado.");
        aviso.setWrapText(true);
        aviso.setMaxWidth(360);
        aviso.setStyle("-fx-text-fill: #555; -fx-font-size: 11px;");

        TextField campoNome = new TextField();
        campoNome.setPromptText("Nome (opcional — deixe vazio para anónimo)");
        TextField campoCategoria = new TextField();
        campoCategoria.setPromptText("Ex: Iluminação, Lixo, Estradas...");
        TextField campoDescricao = new TextField();
        campoDescricao.setPromptText("Descreva a situação");

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.addRow(0, new Label("Nome:"), campoNome);
        grid.addRow(1, new Label("Categoria:"), campoCategoria);
        grid.addRow(2, new Label("Descrição:"), campoDescricao);

        Label referenciaGerada = new Label();
        referenciaGerada.setStyle("-fx-text-fill: #2c6e49; -fx-font-weight: bold;");

        Button botaoSubmeter = new Button("Submeter");
        botaoSubmeter.setOnAction(e -> {
            if (campoCategoria.getText().isBlank() || campoDescricao.getText().isBlank()) {
                referenciaGerada.setStyle("-fx-text-fill: #b00020;");
                referenciaGerada.setText("Preencha pelo menos a categoria e a descrição.");
                return;
            }
            RepositorioFicheiro<Reclamacao> repositorio =
                    new RepositorioFicheiro<>("reclamacoes.txt", Reclamacao::paraLinha, Reclamacao::fromLinha);
            int id = repositorio.proximoId(Reclamacao::getId);
            String nomeFinal = campoNome.getText().isBlank() ? "Anónimo" : campoNome.getText();
            IATriagem.Sugestao sugestao = IATriagem.sugerir(campoCategoria.getText(), campoDescricao.getText());
            Reclamacao nova = new Reclamacao(id, nomeFinal, campoCategoria.getText(), campoDescricao.getText(),
                    "Aberta", LocalDate.now().toString(), sugestao.prioridade, sugestao.departamento, "");
            repositorio.adicionar(nova);
            Auditoria.registar("RECLAMACAO_VISITANTE", "Reclamação anónima/visitante: " + campoCategoria.getText());

            String referencia = "REC-" + String.format("%06d", id);
            referenciaGerada.setStyle("-fx-text-fill: #2c6e49; -fx-font-weight: bold;");
            referenciaGerada.setText("Reclamação registada! A sua referência é " + referencia
                    + "\nIA de triagem (simulada) encaminhou para: " + sugestao.departamento
                    + ". Guarde-a para futura consulta junto da autarquia.");
            campoNome.clear();
            campoCategoria.clear();
            campoDescricao.clear();
        });

        Button botaoFechar = new Button("Fechar");
        botaoFechar.setOnAction(e -> janela.close());

        VBox raizJanela = new VBox(15, aviso, grid, new HBox(10, botaoSubmeter, botaoFechar), referenciaGerada);
        raizJanela.setPadding(new Insets(20));
        janela.setScene(new Scene(raizJanela, 440, 320));
        janela.showAndWait();
    }
}
