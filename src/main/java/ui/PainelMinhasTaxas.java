package ui;

import core.RepositorioFicheiro;
import core.Sessao;
import core.Auditoria;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import model.Taxa;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

/** Portal do cidadão: apenas consulta as suas próprias taxas — emissão é feita pela autarquia. */
public class PainelMinhasTaxas extends BorderPane {

    private final RepositorioFicheiro<Taxa> repositorio =
            new RepositorioFicheiro<>("taxas.txt", Taxa::paraLinha, Taxa::fromLinha);
    private final TableView<Taxa> tabela = new TableView<>();
    private final String nomeCidadao;

    public PainelMinhasTaxas() {
        this.nomeCidadao = Sessao.getInstancia().getUtilizadorActual().getNome();

        Label titulo = new Label("Minhas Taxas e Pagamentos");
        titulo.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");

        tabela.getColumns().setAll(List.of(
                coluna("Descrição", Taxa::getDescricao),
                coluna("Valor (MT)", t -> String.format("%.2f", t.getValor())),
                coluna("Estado", Taxa::getEstado),
                coluna("Data de Pagamento", Taxa::getDataPagamento),
                coluna("Método", t -> t.getMetodoPagamento().isBlank() ? "-" : t.getMetodoPagamento()),
                coluna("Referência", t -> t.getReferenciaPagamento().isBlank() ? "-" : t.getReferenciaPagamento())
        ));
        tabela.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        tabela.setPlaceholder(new Label("Não existem taxas associadas ao seu nome."));

        Button botaoPagar = new Button("Pagar Taxa Seleccionada");
        botaoPagar.setOnAction(e -> abrirPagamento());
        Button botaoActualizar = new Button("Actualizar");
        botaoActualizar.setOnAction(e -> carregar());

        VBox topo = new VBox(10, titulo);
        topo.setPadding(new Insets(15, 15, 0, 15));
        HBox rodape = new HBox(10, botaoPagar, botaoActualizar);
        rodape.setPadding(new Insets(10));

        setTop(topo);
        setCenter(tabela);
        setBottom(rodape);
        BorderPane.setMargin(tabela, new Insets(10, 15, 0, 15));

        carregar();
    }

    private void carregar() {
        List<Taxa> minhas = repositorio.listarTodos().stream()
                .filter(t -> t.getCidadaoNome().equalsIgnoreCase(nomeCidadao))
                .collect(Collectors.toList());
        tabela.setItems(FXCollections.observableArrayList(minhas));
    }

    private void abrirPagamento() {
        Taxa seleccionada = tabela.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarAviso("Seleccione a taxa que pretende pagar.");
            return;
        }
        if (!podeSubmeterPagamento(seleccionada.getEstado())) {
            mostrarAviso("Esta taxa não está disponível para pagamento. Estado actual: " + seleccionada.getEstado());
            return;
        }

        Stage janela = new Stage();
        janela.initModality(Modality.APPLICATION_MODAL);
        janela.setTitle("Submeter Pagamento");

        Label resumo = new Label(seleccionada.getDescricao() + " — " + String.format("%.2f MT", seleccionada.getValor()));
        resumo.setStyle("-fx-font-weight: bold;");

        ComboBox<String> comboMetodo = new ComboBox<>(FXCollections.observableArrayList(
                "M-Pesa", "E-Mola", "Transferência", "Cartão", "Dinheiro no balcão", "Outro"
        ));
        comboMetodo.setEditable(true);
        comboMetodo.setValue(seleccionada.getMetodoPagamento().isBlank() ? "M-Pesa" : seleccionada.getMetodoPagamento());

        TextField campoReferencia = new TextField(seleccionada.getReferenciaPagamento());
        campoReferencia.setPromptText("Ex: MP250708123456, talão, transação bancária...");
        TextArea campoObservacoes = new TextArea(seleccionada.getObservacoes());
        campoObservacoes.setPromptText("Observações opcionais para a tesouraria");
        campoObservacoes.setPrefRowCount(3);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.addRow(0, new Label("Taxa:"), resumo);
        grid.addRow(1, new Label("Método:"), comboMetodo);
        grid.addRow(2, new Label("Referência:"), campoReferencia);
        grid.addRow(3, new Label("Observações:"), campoObservacoes);

        Label resultado = new Label();
        resultado.setWrapText(true);

        Button botaoSubmeter = new Button("Submeter Pagamento");
        botaoSubmeter.setOnAction(e -> {
            if (campoReferencia.getText().isBlank()) {
                resultado.setStyle("-fx-text-fill: #b00020;");
                resultado.setText("Informe a referência ou número do comprovativo.");
                return;
            }
            Taxa paga = new Taxa(seleccionada.getId(), seleccionada.getDescricao(), seleccionada.getValor(),
                    seleccionada.getCidadaoNome(), "Pagamento submetido", LocalDate.now().toString(),
                    comboMetodo.getValue(), campoReferencia.getText(), campoObservacoes.getText());
            repositorio.actualizar(seleccionada, paga);
            Auditoria.registar("PAGAMENTO_TAXA_CIDADAO",
                    nomeCidadao + " submeteu pagamento da taxa " + seleccionada.getId());
            resultado.setStyle("-fx-text-fill: #2c6e49; -fx-font-weight: bold;");
            resultado.setText("Pagamento submetido. Aguarde aprovação da tesouraria/funcionário.");
            carregar();
        });

        Button botaoFechar = new Button("Fechar");
        botaoFechar.setOnAction(e -> janela.close());

        VBox raiz = new VBox(15, grid, new HBox(10, botaoSubmeter, botaoFechar), resultado);
        raiz.setPadding(new Insets(20));
        janela.setScene(new Scene(raiz, 520, 320));
        janela.showAndWait();
    }

    private boolean podeSubmeterPagamento(String estado) {
        return "Pendente".equalsIgnoreCase(estado) || "Pagamento reprovado".equalsIgnoreCase(estado);
    }

    private void mostrarAviso(String mensagem) {
        Alert alerta = new Alert(Alert.AlertType.INFORMATION, mensagem, ButtonType.OK);
        alerta.setHeaderText(null);
        alerta.showAndWait();
    }

    private TableColumn<Taxa, String> coluna(String titulo, java.util.function.Function<Taxa, String> extrator) {
        TableColumn<Taxa, String> col = new TableColumn<>(titulo);
        col.setCellValueFactory(cell -> new javafx.beans.property.SimpleStringProperty(extrator.apply(cell.getValue())));
        return col;
    }
}
