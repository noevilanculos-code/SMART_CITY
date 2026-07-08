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
import model.PasseTransporte;

import java.time.LocalDate;
import java.util.Optional;

public class PainelPassesTransporte extends PainelCRUD<PasseTransporte> {

    public PainelPassesTransporte() {
        super(new RepositorioFicheiro<>("passes_transporte.txt", PasseTransporte::paraLinha, PasseTransporte::fromLinha));

        Button botaoAprovar = new Button("Activar/Aprovar Passe");
        botaoAprovar.setOnAction(e -> decidirPasse(true));
        Button botaoReprovar = new Button("Reprovar Passe");
        botaoReprovar.setOnAction(e -> decidirPasse(false));

        Node rodapeCrud = getBottom();
        VBox rodape = new VBox(8, rodapeCrud, new HBox(10, botaoAprovar, botaoReprovar));
        rodape.setPadding(new Insets(0, 10, 10, 10));
        setBottom(rodape);
    }

    @Override
    protected String getTitulo() { return "Passes de Transporte e Carteira Municipal"; }

    @Override
    protected String getTipoRegistoParaHistorico() { return "PASSE"; }

    @Override
    protected int getIdDoRegisto(PasseTransporte objeto) { return objeto.getId(); }

    @Override
    protected String extrairEstado(PasseTransporte objeto) { return objeto.getEstado(); }

    @Override
    protected String extrairCidadaoAlvo(PasseTransporte objeto) { return objeto.getCidadaoNome(); }

    @Override
    protected Node construirPainelDetalhes(PasseTransporte item) {
        return PainelDetalhesRegisto.construir("PASSE", item.getId());
    }

    @Override
    protected void configurarColunas(TableView<PasseTransporte> tabela) {
        tabela.getColumns().setAll(java.util.List.of(
                coluna("ID", p -> String.valueOf(p.getId())),
                coluna("Cidadão", PasseTransporte::getCidadaoNome),
                coluna("Tipo", PasseTransporte::getTipoPasse),
                coluna("Zona", PasseTransporte::getZona),
                coluna("Valor (MT)", p -> String.format("%.2f", p.getValor())),
                coluna("Estado", PasseTransporte::getEstado),
                coluna("Validade", p -> p.getValidadeInicio() + " a " + p.getValidadeFim()),
                coluna("Método", PasseTransporte::getMetodoPagamento),
                coluna("Referência", PasseTransporte::getReferenciaPagamento)
        ));
    }

    private TextField campoCidadao, campoZona, campoValor, campoDataPedido, campoInicio, campoFim, campoMetodo, campoReferencia;
    private TextArea campoObservacoes;
    private ComboBox<String> comboTipo, comboEstado;

    @Override
    protected GridPane construirFormulario(PasseTransporte existente) {
        GridPane grid = new GridPane();
        campoCidadao = new TextField(existente != null ? existente.getCidadaoNome() : "");
        comboTipo = new ComboBox<>(FXCollections.observableArrayList("Mensal normal", "Mensal estudante", "Mensal idoso", "Semanal", "Diário"));
        comboTipo.setEditable(true);
        comboTipo.setValue(existente != null ? existente.getTipoPasse() : "Mensal normal");
        campoZona = new TextField(existente != null ? existente.getZona() : "Zona A");
        campoValor = new TextField(existente != null ? String.valueOf(existente.getValor()) : "0.0");
        comboEstado = new ComboBox<>(FXCollections.observableArrayList("Pagamento submetido", "Ativo", "Reprovado", "Expirado", "Cancelado"));
        comboEstado.setValue(existente != null ? existente.getEstado() : "Pagamento submetido");
        campoDataPedido = new TextField(existente != null ? existente.getDataPedido() : LocalDate.now().toString());
        campoInicio = new TextField(existente != null ? existente.getValidadeInicio() : "-");
        campoFim = new TextField(existente != null ? existente.getValidadeFim() : "-");
        campoMetodo = new TextField(existente != null ? existente.getMetodoPagamento() : "");
        campoReferencia = new TextField(existente != null ? existente.getReferenciaPagamento() : "");
        campoObservacoes = new TextArea(existente != null ? existente.getObservacoes() : "");
        campoObservacoes.setPrefRowCount(3);

        grid.addRow(0, new Label("Cidadão:"), campoCidadao);
        grid.addRow(1, new Label("Tipo:"), comboTipo);
        grid.addRow(2, new Label("Zona:"), campoZona);
        grid.addRow(3, new Label("Valor:"), campoValor);
        grid.addRow(4, new Label("Estado:"), comboEstado);
        grid.addRow(5, new Label("Data pedido:"), campoDataPedido);
        grid.addRow(6, new Label("Validade início:"), campoInicio);
        grid.addRow(7, new Label("Validade fim:"), campoFim);
        grid.addRow(8, new Label("Método:"), campoMetodo);
        grid.addRow(9, new Label("Referência:"), campoReferencia);
        grid.addRow(10, new Label("Observações:"), campoObservacoes);
        return grid;
    }

    @Override
    protected PasseTransporte obterDoFormulario(PasseTransporte existente) {
        int id = existente != null ? existente.getId() : repositorio.proximoId(PasseTransporte::getId);
        return new PasseTransporte(id, campoCidadao.getText(), comboTipo.getValue(), campoZona.getText(),
                Double.parseDouble(campoValor.getText().replace(",", ".")), comboEstado.getValue(),
                campoDataPedido.getText(), campoInicio.getText(), campoFim.getText(), campoMetodo.getText(),
                campoReferencia.getText(), campoObservacoes.getText());
    }

    private void decidirPasse(boolean aprovar) {
        PasseTransporte seleccionado = tabela.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAviso("Seleccione um passe.");
            return;
        }
        if (!"Pagamento submetido".equalsIgnoreCase(seleccionado.getEstado())) {
            mostrarAviso("Só pode aprovar/reprovar passes com pagamento submetido.");
            return;
        }

        String novoEstado = aprovar ? "Ativo" : "Reprovado";
        String observacoes = seleccionado.getObservacoes();
        if (!aprovar) {
            TextInputDialog dialogo = new TextInputDialog();
            dialogo.setTitle("Motivo da Reprovação");
            dialogo.setHeaderText(null);
            dialogo.setContentText("Indique o motivo:");
            Optional<String> motivo = dialogo.showAndWait();
            if (motivo.isEmpty()) return;
            observacoes = (observacoes == null || observacoes.isBlank() ? "" : observacoes + " | ")
                    + "Reprovado: " + motivo.get();
        }

        LocalDate inicio = LocalDate.now();
        LocalDate fim = inicio.plusDays(diasValidade(seleccionado.getTipoPasse()));
        PasseTransporte actualizado = new PasseTransporte(seleccionado.getId(), seleccionado.getCidadaoNome(),
                seleccionado.getTipoPasse(), seleccionado.getZona(), seleccionado.getValor(), novoEstado,
                seleccionado.getDataPedido(), aprovar ? inicio.toString() : seleccionado.getValidadeInicio(),
                aprovar ? fim.toString() : seleccionado.getValidadeFim(), seleccionado.getMetodoPagamento(),
                seleccionado.getReferenciaPagamento(), observacoes);

        repositorio.actualizar(seleccionado, actualizado);
        Historico.registar("PASSE", seleccionado.getId(), seleccionado.getEstado(), novoEstado);
        Notificador.notificarCidadao(seleccionado.getCidadaoNome(),
                "O seu passe PAS-" + String.format("%06d", seleccionado.getId()) + " foi "
                        + (aprovar ? "activado até " + fim + "." : "reprovado. Consulte as observações."));
        Auditoria.registar(aprovar ? "APROVAR_PASSE" : "REPROVAR_PASSE",
                "Passe " + seleccionado.getId() + " -> " + novoEstado);
        carregarDados();
    }

    private int diasValidade(String tipo) {
        if (tipo == null) return 30;
        if (tipo.toLowerCase().contains("diário")) return 1;
        if (tipo.toLowerCase().contains("semanal")) return 7;
        return 30;
    }
}
