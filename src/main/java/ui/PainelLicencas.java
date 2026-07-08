package ui;

import core.RepositorioFicheiro;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import model.Licenca;

import java.time.LocalDate;

public class PainelLicencas extends PainelCRUD<Licenca> {

    public PainelLicencas() {
        super(new RepositorioFicheiro<>("licencas.txt", Licenca::paraLinha, Licenca::fromLinha));

        Button botaoQr = new Button("Ver QR / Código");
        botaoQr.setOnAction(e -> mostrarCodigoValidacao());
        Node rodapeCrud = getBottom();
        VBox rodape = new VBox(8, rodapeCrud, new HBox(10, botaoQr));
        rodape.setPadding(new Insets(0, 10, 10, 10));
        setBottom(rodape);
    }

    @Override
    protected String getTitulo() { return "Licenciamento (Comercial, Construção, Eventos)"; }

    @Override
    protected String getTipoRegistoParaHistorico() { return "LICENCA"; }

    @Override
    protected int getIdDoRegisto(Licenca objeto) { return objeto.getId(); }

    @Override
    protected String extrairEstado(Licenca objeto) { return objeto.getEstado(); }

    @Override
    protected String extrairCidadaoAlvo(Licenca objeto) { return objeto.getRequerente(); }

    @Override
    protected Node construirPainelDetalhes(Licenca item) {
        return PainelDetalhesRegisto.construir("LICENCA", item.getId());
    }

    @Override
    protected void configurarColunas(TableView<Licenca> tabela) {
        tabela.getColumns().setAll(java.util.List.of(
                coluna("ID", l -> String.valueOf(l.getId())),
                coluna("Tipo", Licenca::getTipo),
                coluna("Requerente", Licenca::getRequerente),
                coluna("Descrição", Licenca::getDescricao),
                coluna("Estado", Licenca::getEstado),
                coluna("Data Pedido", Licenca::getDataPedido),
                coluna("Data Emissão", Licenca::getDataEmissao),
                coluna("Código Validação", Licenca::getCodigoValidacao)
        ));
    }

    private ComboBox<String> comboTipo, comboEstado;
    private TextField campoRequerente, campoDescricao, campoDataPedido, campoDataEmissao, campoCodigo;

    @Override
    protected GridPane construirFormulario(Licenca existente) {
        GridPane grid = new GridPane();
        comboTipo = new ComboBox<>(javafx.collections.FXCollections.observableArrayList("Comercial", "Construção", "Evento"));
        comboTipo.setValue(existente != null ? existente.getTipo() : "Comercial");
        campoRequerente = new TextField(existente != null ? existente.getRequerente() : "");
        campoDescricao = new TextField(existente != null ? existente.getDescricao() : "");
        comboEstado = new ComboBox<>(javafx.collections.FXCollections.observableArrayList("Pendente", "Aprovada", "Rejeitada"));
        comboEstado.setValue(existente != null ? existente.getEstado() : "Pendente");
        campoDataPedido = new TextField(existente != null ? existente.getDataPedido() : LocalDate.now().toString());
        campoDataEmissao = new TextField(existente != null ? existente.getDataEmissao() : "-");
        campoCodigo = new TextField(existente != null ? existente.getCodigoValidacao() : "");
        campoCodigo.setPromptText("Gerado automaticamente se ficar vazio");

        grid.addRow(0, new Label("Tipo:"), comboTipo);
        grid.addRow(1, new Label("Requerente:"), campoRequerente);
        grid.addRow(2, new Label("Descrição:"), campoDescricao);
        grid.addRow(3, new Label("Estado:"), comboEstado);
        grid.addRow(4, new Label("Data do Pedido (AAAA-MM-DD):"), campoDataPedido);
        grid.addRow(5, new Label("Data de Emissão:"), campoDataEmissao);
        grid.addRow(6, new Label("Código validação/QR:"), campoCodigo);
        return grid;
    }

    @Override
    protected Licenca obterDoFormulario(Licenca existente) {
        int id = existente != null ? existente.getId() : repositorio.proximoId(Licenca::getId);
        return new Licenca(id, comboTipo.getValue(), campoRequerente.getText(), campoDescricao.getText(),
                comboEstado.getValue(), campoDataPedido.getText(), campoDataEmissao.getText(), campoCodigo.getText());
    }

    private void mostrarCodigoValidacao() {
        Licenca seleccionada = tabela.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarAviso("Seleccione uma licença.");
            return;
        }
        Stage janela = new Stage();
        janela.initModality(Modality.APPLICATION_MODAL);
        janela.setTitle("QR / Código de Validação");

        Label titulo = new Label("Licença " + seleccionada.getTipo());
        titulo.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");
        Label codigo = new Label(seleccionada.getCodigoValidacao());
        codigo.setStyle("-fx-font-size: 16px; -fx-font-family: 'Consolas'; -fx-font-weight: bold;");
        Label qr = new Label(qrSimulado(seleccionada.getCodigoValidacao()));
        qr.setStyle("-fx-font-family: 'Consolas'; -fx-font-size: 12px; -fx-background-color: white; -fx-border-color: black; -fx-padding: 12;");
        Label texto = new Label("Validação municipal simulada. Em produção, este código seria convertido em QR Code real.");
        texto.setWrapText(true);

        VBox raiz = new VBox(12, titulo, codigo, qr, texto);
        raiz.setPadding(new Insets(20));
        janela.setScene(new Scene(raiz, 420, 430));
        janela.showAndWait();
    }

    private String qrSimulado(String codigo) {
        StringBuilder sb = new StringBuilder();
        int hash = Math.abs(codigo.hashCode());
        for (int y = 0; y < 13; y++) {
            for (int x = 0; x < 13; x++) {
                boolean marcador = (x < 3 && y < 3) || (x > 9 && y < 3) || (x < 3 && y > 9);
                boolean ponto = marcador || ((hash >> ((x + y * 3) % 24)) & 1) == 1;
                sb.append(ponto ? "██" : "  ");
            }
            sb.append("\n");
        }
        return sb.toString();
    }
}
