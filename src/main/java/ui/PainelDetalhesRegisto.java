package ui;

import core.Comentarios;
import core.Historico;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import model.Comentario;
import model.HistoricoEstado;

import java.util.List;
import java.util.stream.Collectors;

/** Constrói o painel de "Detalhes" (linha do tempo de estados + comentários internos) de um registo. */
public class PainelDetalhesRegisto {

    public static VBox construir(String tipoRegisto, int idRegisto) {
        String referencia = tipoRegisto + "-" + String.format("%06d", idRegisto);

        Label titulo = new Label("Detalhes — Referência " + referencia);
        titulo.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

        // --- Linha do tempo ---
        Label tituloHistorico = new Label("Linha do Tempo (Histórico de Estados)");
        tituloHistorico.setStyle("-fx-font-weight: bold;");

        TableView<HistoricoEstado> tabelaHistorico = new TableView<>();
        TableColumn<HistoricoEstado, String> colData = new TableColumn<>("Data/Hora");
        colData.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getDataHora()));
        TableColumn<HistoricoEstado, String> colDe = new TableColumn<>("De");
        colDe.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getEstadoAnterior()));
        TableColumn<HistoricoEstado, String> colPara = new TableColumn<>("Para");
        colPara.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getEstadoNovo()));
        tabelaHistorico.getColumns().setAll(List.of(colData, colDe, colPara));
        tabelaHistorico.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        tabelaHistorico.setPrefHeight(140);
        tabelaHistorico.setPlaceholder(new Label("Ainda sem mudanças de estado registadas."));
        tabelaHistorico.setItems(FXCollections.observableArrayList(Historico.consultar(tipoRegisto, idRegisto)));

        // --- Comentários internos ---
        Label tituloComentarios = new Label("Comentários Internos (entre departamentos)");
        tituloComentarios.setStyle("-fx-font-weight: bold;");

        ListView<String> listaComentarios = new ListView<>();
        listaComentarios.setPrefHeight(140);

        Runnable recarregarComentarios = () -> {
            List<String> linhas = Comentarios.consultar(tipoRegisto, idRegisto).stream()
                    .map(c -> "[" + c.getDataHora() + "] " + c.getAutor() + ": " + c.getTexto())
                    .collect(Collectors.toList());
            listaComentarios.setItems(FXCollections.observableArrayList(linhas));
        };
        recarregarComentarios.run();

        TextField campoNovoComentario = new TextField();
        campoNovoComentario.setPromptText("Escrever um comentário interno...");
        Button botaoAdicionar = new Button("Adicionar");
        botaoAdicionar.setOnAction(e -> {
            if (!campoNovoComentario.getText().isBlank()) {
                Comentarios.adicionar(tipoRegisto, idRegisto, campoNovoComentario.getText());
                campoNovoComentario.clear();
                recarregarComentarios.run();
            }
        });

        VBox raiz = new VBox(12, titulo,
                tituloHistorico, tabelaHistorico,
                tituloComentarios, listaComentarios,
                new HBox(10, campoNovoComentario, botaoAdicionar));
        raiz.setPadding(new Insets(20));
        HBox.setHgrow(campoNovoComentario, javafx.scene.layout.Priority.ALWAYS);
        return raiz;
    }
}
