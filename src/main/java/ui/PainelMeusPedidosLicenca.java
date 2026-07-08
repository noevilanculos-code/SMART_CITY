package ui;

import core.Auditoria;
import core.RepositorioFicheiro;
import core.Sessao;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import model.Licenca;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

/** Portal do cidadão: vê e submete pedidos de licença — a aprovação é feita pelo Funcionário/Admin. */
public class PainelMeusPedidosLicenca extends BorderPane {

    private final RepositorioFicheiro<Licenca> repositorio =
            new RepositorioFicheiro<>("licencas.txt", Licenca::paraLinha, Licenca::fromLinha);
    private final TableView<Licenca> tabela = new TableView<>();
    private final String nomeCidadao;

    public PainelMeusPedidosLicenca() {
        this.nomeCidadao = Sessao.getInstancia().getUtilizadorActual().getNome();

        Label titulo = new Label("Meus Pedidos de Licença");
        titulo.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");

        tabela.getColumns().setAll(List.of(
                coluna("Tipo", Licenca::getTipo),
                coluna("Descrição", Licenca::getDescricao),
                coluna("Estado", Licenca::getEstado),
                coluna("Data do Pedido", Licenca::getDataPedido),
                coluna("Data de Emissão", Licenca::getDataEmissao)
        ));
        tabela.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        tabela.setPlaceholder(new Label("Ainda não submeteu nenhum pedido de licença."));

        Button botaoNovo = new Button("Novo Pedido");
        botaoNovo.setOnAction(e -> abrirFormulario());
        Button botaoActualizar = new Button("Actualizar");
        botaoActualizar.setOnAction(e -> carregar());

        VBox topo = new VBox(10, titulo);
        topo.setPadding(new Insets(15, 15, 0, 15));
        HBox botoes = new HBox(10, botaoNovo, botaoActualizar);
        botoes.setPadding(new Insets(10));

        setTop(topo);
        setCenter(tabela);
        setBottom(botoes);
        BorderPane.setMargin(tabela, new Insets(10, 15, 0, 15));

        carregar();
    }

    private void carregar() {
        List<Licenca> minhas = repositorio.listarTodos().stream()
                .filter(l -> l.getRequerente().equalsIgnoreCase(nomeCidadao))
                .collect(Collectors.toList());
        tabela.setItems(FXCollections.observableArrayList(minhas));
    }

    private void abrirFormulario() {
        Stage janela = new Stage();
        janela.initModality(Modality.APPLICATION_MODAL);
        janela.setTitle("Novo Pedido de Licença");

        ComboBox<String> comboTipo = new ComboBox<>(FXCollections.observableArrayList("Comercial", "Construção", "Evento"));
        comboTipo.setValue("Comercial");
        TextField campoDescricao = new TextField();
        campoDescricao.setPromptText("Descreva o pedido");

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.addRow(0, new Label("Tipo:"), comboTipo);
        grid.addRow(1, new Label("Descrição:"), campoDescricao);

        Label referenciaGerada = new Label();
        referenciaGerada.setStyle("-fx-text-fill: #2c6e49; -fx-font-weight: bold;");
        referenciaGerada.setWrapText(true);
        referenciaGerada.setMaxWidth(320);

        Button botaoSubmeter = new Button("Submeter Pedido");
        botaoSubmeter.setOnAction(e -> {
            if (campoDescricao.getText().isBlank()) {
                referenciaGerada.setStyle("-fx-text-fill: #b00020;");
                referenciaGerada.setText("Preencha a descrição do pedido.");
                return;
            }
            int id = repositorio.proximoId(Licenca::getId);
            Licenca nova = new Licenca(id, comboTipo.getValue(), nomeCidadao, campoDescricao.getText(),
                    "Pendente", LocalDate.now().toString(), "-");
            repositorio.adicionar(nova);
            Auditoria.registar("PEDIDO_LICENCA_CIDADAO", "Cidadão " + nomeCidadao + " pediu licença: " + comboTipo.getValue());
            String referencia = "LIC-" + String.format("%06d", id);
            referenciaGerada.setStyle("-fx-text-fill: #2c6e49; -fx-font-weight: bold;");
            referenciaGerada.setText("Pedido submetido! Referência: " + referencia);
            carregar();
        });

        Button botaoCancelar = new Button("Fechar");
        botaoCancelar.setOnAction(e -> janela.close());

        VBox raiz = new VBox(15, grid, new HBox(10, botaoSubmeter, botaoCancelar), referenciaGerada);
        raiz.setPadding(new Insets(20));
        janela.setScene(new Scene(raiz));
        janela.showAndWait();
    }

    private TableColumn<Licenca, String> coluna(String titulo, java.util.function.Function<Licenca, String> extrator) {
        TableColumn<Licenca, String> col = new TableColumn<>(titulo);
        col.setCellValueFactory(cell -> new javafx.beans.property.SimpleStringProperty(extrator.apply(cell.getValue())));
        return col;
    }
}
