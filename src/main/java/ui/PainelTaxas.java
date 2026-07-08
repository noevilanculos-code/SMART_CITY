package ui;

import core.Auditoria;
import core.Historico;
import core.Notificador;
import core.RepositorioFicheiro;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.TextInputDialog;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import model.Taxa;

import java.time.LocalDate;
import java.util.Optional;

public class PainelTaxas extends PainelCRUD<Taxa> {

    public PainelTaxas() {
        super(new RepositorioFicheiro<>("taxas.txt", Taxa::paraLinha, Taxa::fromLinha));

        Button botaoAprovar = new Button("Aprovar Pagamento");
        botaoAprovar.setOnAction(e -> decidirPagamento(true));
        Button botaoReprovar = new Button("Reprovar Pagamento");
        botaoReprovar.setOnAction(e -> decidirPagamento(false));

        Node rodapeCrud = getBottom();
        VBox rodape = new VBox(8, rodapeCrud, new HBox(10, botaoAprovar, botaoReprovar));
        rodape.setPadding(new Insets(0, 10, 10, 10));
        setBottom(rodape);
    }

    @Override
    protected String getTitulo() { return "Pagamentos e Taxas Municipais"; }

    @Override
    protected String getTipoRegistoParaHistorico() { return "TAXA"; }

    @Override
    protected int getIdDoRegisto(Taxa objeto) { return objeto.getId(); }

    @Override
    protected String extrairEstado(Taxa objeto) { return objeto.getEstado(); }

    @Override
    protected String extrairCidadaoAlvo(Taxa objeto) { return objeto.getCidadaoNome(); }

    @Override
    protected Node construirPainelDetalhes(Taxa item) {
        return PainelDetalhesRegisto.construir("TAXA", item.getId());
    }

    @Override
    protected void configurarColunas(TableView<Taxa> tabela) {
        tabela.getColumns().setAll(java.util.List.of(
                coluna("ID", t -> String.valueOf(t.getId())),
                coluna("Descrição", Taxa::getDescricao),
                coluna("Valor (MT)", t -> String.format("%.2f", t.getValor())),
                coluna("Cidadão", Taxa::getCidadaoNome),
                coluna("Estado", Taxa::getEstado),
                coluna("Data de Pagamento", Taxa::getDataPagamento),
                coluna("Método", t -> t.getMetodoPagamento().isBlank() ? "-" : t.getMetodoPagamento()),
                coluna("Referência", t -> t.getReferenciaPagamento().isBlank() ? "-" : t.getReferenciaPagamento())
        ));
    }

    private TextField campoDescricao, campoValor, campoCidadao, campoDataPagamento, campoReferencia;
    private ComboBox<String> comboEstado;
    private ComboBox<String> comboMetodo;
    private TextArea campoObservacoes;

    @Override
    protected GridPane construirFormulario(Taxa existente) {
        GridPane grid = new GridPane();
        campoDescricao = new TextField(existente != null ? existente.getDescricao() : "");
        campoValor = new TextField(existente != null ? String.valueOf(existente.getValor()) : "0.0");
        campoCidadao = new TextField(existente != null ? existente.getCidadaoNome() : "");
        comboEstado = new ComboBox<>(FXCollections.observableArrayList(
                "Pendente", "Pagamento submetido", "Pagamento aprovado", "Pagamento reprovado", "Paga"
        ));
        comboEstado.setValue(existente != null ? existente.getEstado() : "Pendente");
        campoDataPagamento = new TextField(existente != null ? existente.getDataPagamento() : "-");
        comboMetodo = new ComboBox<>(FXCollections.observableArrayList("M-Pesa", "E-Mola", "Transferência", "Cartão", "Dinheiro no balcão", "Outro"));
        comboMetodo.setEditable(true);
        comboMetodo.setValue(existente != null && !existente.getMetodoPagamento().isBlank() ? existente.getMetodoPagamento() : "M-Pesa");
        campoReferencia = new TextField(existente != null ? existente.getReferenciaPagamento() : "");
        campoObservacoes = new TextArea(existente != null ? existente.getObservacoes() : "");
        campoObservacoes.setPrefRowCount(3);

        grid.addRow(0, new Label("Descrição (ex: Licença comercial):"), campoDescricao);
        grid.addRow(1, new Label("Valor (MT):"), campoValor);
        grid.addRow(2, new Label("Cidadão / Empresa:"), campoCidadao);
        grid.addRow(3, new Label("Estado:"), comboEstado);
        grid.addRow(4, new Label("Data de Pagamento:"), campoDataPagamento);
        grid.addRow(5, new Label("Método:"), comboMetodo);
        grid.addRow(6, new Label("Referência/Comprovativo:"), campoReferencia);
        grid.addRow(7, new Label("Observações:"), campoObservacoes);
        return grid;
    }

    @Override
    protected Taxa obterDoFormulario(Taxa existente) {
        int id = existente != null ? existente.getId() : repositorio.proximoId(Taxa::getId);
        double valor = Double.parseDouble(campoValor.getText().replace(",", "."));
        return new Taxa(id, campoDescricao.getText(), valor, campoCidadao.getText(),
                comboEstado.getValue(), campoDataPagamento.getText(), comboMetodo.getValue(),
                campoReferencia.getText(), campoObservacoes.getText());
    }

    private void decidirPagamento(boolean aprovar) {
        Taxa seleccionada = tabela.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarAviso("Seleccione uma taxa na tabela.");
            return;
        }
        if (!"Pagamento submetido".equalsIgnoreCase(seleccionada.getEstado())) {
            mostrarAviso("Só é possível aprovar/reprovar taxas com estado \"Pagamento submetido\".");
            return;
        }

        String novoEstado = aprovar ? "Pagamento aprovado" : "Pagamento reprovado";
        String observacoes = seleccionada.getObservacoes();
        if (!aprovar) {
            TextInputDialog dialogo = new TextInputDialog();
            dialogo.setTitle("Motivo da Reprovação");
            dialogo.setHeaderText(null);
            dialogo.setContentText("Indique o motivo:");
            Optional<String> motivo = dialogo.showAndWait();
            if (motivo.isEmpty()) {
                return;
            }
            observacoes = (observacoes == null || observacoes.isBlank() ? "" : observacoes + " | ")
                    + "Reprovado: " + motivo.get();
        }

        Taxa actualizada = new Taxa(seleccionada.getId(), seleccionada.getDescricao(), seleccionada.getValor(),
                seleccionada.getCidadaoNome(), novoEstado,
                seleccionada.getDataPagamento().equals("-") ? LocalDate.now().toString() : seleccionada.getDataPagamento(),
                seleccionada.getMetodoPagamento(), seleccionada.getReferenciaPagamento(), observacoes);

        repositorio.actualizar(seleccionada, actualizada);
        Historico.registar("TAXA", seleccionada.getId(), seleccionada.getEstado(), novoEstado);
        Notificador.notificarCidadao(seleccionada.getCidadaoNome(),
                "O pagamento da taxa TAXA-" + String.format("%06d", seleccionada.getId())
                        + " foi " + (aprovar ? "aprovado." : "reprovado. Consulte as observações do município."));
        Auditoria.registar(aprovar ? "APROVAR_PAGAMENTO_TAXA" : "REPROVAR_PAGAMENTO_TAXA",
                "Taxa " + seleccionada.getId() + " de " + seleccionada.getCidadaoNome() + " -> " + novoEstado);
        carregarDados();
    }

}
