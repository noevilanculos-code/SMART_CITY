package ui;

import core.Auditoria;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import model.LogAuditoria;

public class PainelAuditoria extends BorderPane {

    private final TableView<LogAuditoria> tabela = new TableView<>();

    public PainelAuditoria() {
        Label titulo = new Label("Auditoria e Registo de Actividade");
        titulo.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");

        TableColumn<LogAuditoria, String> colData = new TableColumn<>("Data/Hora");
        colData.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDataHora()));
        TableColumn<LogAuditoria, String> colUtilizador = new TableColumn<>("Utilizador");
        colUtilizador.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getUtilizador()));
        TableColumn<LogAuditoria, String> colAccao = new TableColumn<>("Acção");
        colAccao.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getAccao()));
        TableColumn<LogAuditoria, String> colDetalhes = new TableColumn<>("Detalhes");
        colDetalhes.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDetalhes()));
        TableColumn<LogAuditoria, String> colIp = new TableColumn<>("IP Simulado");
        colIp.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getIpSimulado()));
        TableColumn<LogAuditoria, String> colAntes = new TableColumn<>("Antes");
        colAntes.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getAntes()));
        TableColumn<LogAuditoria, String> colDepois = new TableColumn<>("Depois");
        colDepois.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDepois()));

        tabela.getColumns().setAll(java.util.List.of(colData, colUtilizador, colAccao, colDetalhes, colIp, colAntes, colDepois));
        tabela.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        tabela.setPlaceholder(new Label("Ainda não há actividade registada."));

        Button btnActualizar = new Button("Actualizar");
        btnActualizar.setOnAction(e -> carregarDados());

        VBox topo = new VBox(10, titulo);
        topo.setPadding(new Insets(15, 15, 0, 15));
        VBox rodape = new VBox(btnActualizar);
        rodape.setPadding(new Insets(10));

        setTop(topo);
        setCenter(tabela);
        setBottom(rodape);
        BorderPane.setMargin(tabela, new Insets(10, 15, 0, 15));

        carregarDados();
    }

    private void carregarDados() {
        java.util.List<LogAuditoria> lista = Auditoria.getRepo().listarTodos();
        java.util.Collections.reverse(lista);
        tabela.setItems(FXCollections.observableArrayList(lista));
    }
}
