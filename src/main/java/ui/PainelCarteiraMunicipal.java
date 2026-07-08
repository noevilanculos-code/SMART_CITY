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
import model.PasseTransporte;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

public class PainelCarteiraMunicipal extends BorderPane {

    private final RepositorioFicheiro<PasseTransporte> repositorio =
            new RepositorioFicheiro<>("passes_transporte.txt", PasseTransporte::paraLinha, PasseTransporte::fromLinha);
    private final TableView<PasseTransporte> tabela = new TableView<>();
    private final String nomeCidadao;

    public PainelCarteiraMunicipal() {
        this.nomeCidadao = Sessao.getInstancia().getUtilizadorActual().getNome();

        Label titulo = new Label("Carteira Municipal — Passes e Mobilidade");
        titulo.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");
        Label subtitulo = new Label("Solicite ou recarregue passe de transporte com validação posterior do funcionário.");
        subtitulo.setStyle("-fx-text-fill: #555;");

        tabela.getColumns().setAll(List.of(
                coluna("Ref.", p -> "PAS-" + String.format("%06d", p.getId())),
                coluna("Tipo", PasseTransporte::getTipoPasse),
                coluna("Zona", PasseTransporte::getZona),
                coluna("Valor (MT)", p -> String.format("%.2f", p.getValor())),
                coluna("Estado", PasseTransporte::getEstado),
                coluna("Validade", p -> p.getValidadeInicio() + " a " + p.getValidadeFim()),
                coluna("Método", p -> p.getMetodoPagamento().isBlank() ? "-" : p.getMetodoPagamento()),
                coluna("Referência", p -> p.getReferenciaPagamento().isBlank() ? "-" : p.getReferenciaPagamento())
        ));
        tabela.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        tabela.setPlaceholder(new Label("Ainda não tem passes municipais registados."));

        Button botaoNovo = new Button("Comprar/Recarregar Passe");
        botaoNovo.setOnAction(e -> abrirFormulario());
        Button botaoActualizar = new Button("Actualizar");
        botaoActualizar.setOnAction(e -> carregar());

        VBox topo = new VBox(6, titulo, subtitulo);
        topo.setPadding(new Insets(15, 15, 0, 15));
        HBox rodape = new HBox(10, botaoNovo, botaoActualizar);
        rodape.setPadding(new Insets(10));

        setTop(topo);
        setCenter(tabela);
        setBottom(rodape);
        BorderPane.setMargin(tabela, new Insets(10, 15, 0, 15));

        carregar();
    }

    private void carregar() {
        tabela.setItems(FXCollections.observableArrayList(repositorio.listarTodos().stream()
                .filter(p -> p.getCidadaoNome().equalsIgnoreCase(nomeCidadao))
                .collect(Collectors.toList())));
    }

    private void abrirFormulario() {
        Stage janela = new Stage();
        janela.initModality(Modality.APPLICATION_MODAL);
        janela.setTitle("Comprar/Recarregar Passe");

        ComboBox<String> comboTipo = new ComboBox<>(FXCollections.observableArrayList(
                "Mensal normal", "Mensal estudante", "Mensal idoso", "Semanal", "Diário"
        ));
        comboTipo.setValue("Mensal normal");
        ComboBox<String> comboZona = new ComboBox<>(FXCollections.observableArrayList("Zona A", "Zona B", "Zona C", "Todas as zonas"));
        comboZona.setValue("Zona A");
        ComboBox<String> comboMetodo = new ComboBox<>(FXCollections.observableArrayList("M-Pesa", "E-Mola", "Transferência", "Cartão", "Outro"));
        comboMetodo.setEditable(true);
        comboMetodo.setValue("M-Pesa");
        TextField campoReferencia = new TextField();
        campoReferencia.setPromptText("Referência do pagamento");
        TextArea campoObservacoes = new TextArea();
        campoObservacoes.setPromptText("Observações opcionais");
        campoObservacoes.setPrefRowCount(2);
        Label valor = new Label();
        Runnable atualizarValor = () -> valor.setText(String.format("%.2f MT", calcularValor(comboTipo.getValue(), comboZona.getValue())));
        comboTipo.setOnAction(e -> atualizarValor.run());
        comboZona.setOnAction(e -> atualizarValor.run());
        atualizarValor.run();

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.addRow(0, new Label("Tipo de passe:"), comboTipo);
        grid.addRow(1, new Label("Zona:"), comboZona);
        grid.addRow(2, new Label("Valor:"), valor);
        grid.addRow(3, new Label("Método:"), comboMetodo);
        grid.addRow(4, new Label("Referência:"), campoReferencia);
        grid.addRow(5, new Label("Observações:"), campoObservacoes);

        Label resultado = new Label();
        resultado.setWrapText(true);

        Button botaoSubmeter = new Button("Submeter Pagamento");
        botaoSubmeter.setOnAction(e -> {
            if (campoReferencia.getText().isBlank()) {
                resultado.setStyle("-fx-text-fill: #b00020;");
                resultado.setText("Informe a referência do pagamento.");
                return;
            }
            int id = repositorio.proximoId(PasseTransporte::getId);
            PasseTransporte passe = new PasseTransporte(id, nomeCidadao, comboTipo.getValue(), comboZona.getValue(),
                    calcularValor(comboTipo.getValue(), comboZona.getValue()), "Pagamento submetido",
                    LocalDate.now().toString(), "-", "-", comboMetodo.getValue(), campoReferencia.getText(),
                    campoObservacoes.getText());
            repositorio.adicionar(passe);
            Auditoria.registar("PASSE_TRANSPORTE_CIDADAO", nomeCidadao + " submeteu pagamento de passe.");
            resultado.setStyle("-fx-text-fill: #2c6e49; -fx-font-weight: bold;");
            resultado.setText("Passe submetido para validação: PAS-" + String.format("%06d", id));
            carregar();
        });

        Button botaoFechar = new Button("Fechar");
        botaoFechar.setOnAction(e -> janela.close());

        VBox raiz = new VBox(15, grid, new HBox(10, botaoSubmeter, botaoFechar), resultado);
        raiz.setPadding(new Insets(20));
        janela.setScene(new Scene(raiz, 520, 390));
        janela.showAndWait();
    }

    private double calcularValor(String tipo, String zona) {
        double base;
        switch (tipo) {
            case "Mensal estudante": base = 350; break;
            case "Mensal idoso": base = 250; break;
            case "Semanal": base = 180; break;
            case "Diário": base = 40; break;
            default: base = 650; break;
        }
        if ("Zona B".equals(zona)) return base * 1.25;
        if ("Zona C".equals(zona)) return base * 1.5;
        if ("Todas as zonas".equals(zona)) return base * 1.8;
        return base;
    }

    private TableColumn<PasseTransporte, String> coluna(String titulo, java.util.function.Function<PasseTransporte, String> extrator) {
        TableColumn<PasseTransporte, String> col = new TableColumn<>(titulo);
        col.setCellValueFactory(cell -> new javafx.beans.property.SimpleStringProperty(extrator.apply(cell.getValue())));
        return col;
    }
}
