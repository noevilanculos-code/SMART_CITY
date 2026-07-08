package ui;

import core.RepositorioFicheiro;
import javafx.collections.FXCollections;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.stage.FileChooser;
import model.OrdemTrabalho;

import java.io.File;
import java.time.LocalDate;

public class PainelOrdensTrabalho extends PainelCRUD<OrdemTrabalho> {

    public PainelOrdensTrabalho() {
        super(new RepositorioFicheiro<>("ordens_trabalho.txt", OrdemTrabalho::paraLinha, OrdemTrabalho::fromLinha));
    }

    @Override
    protected String getTitulo() { return "Ordens de Trabalho — Equipas de Campo"; }

    @Override
    protected String getTipoRegistoParaHistorico() { return "ORDEM_TRABALHO"; }

    @Override
    protected int getIdDoRegisto(OrdemTrabalho objeto) { return objeto.getId(); }

    @Override
    protected String extrairEstado(OrdemTrabalho objeto) { return objeto.getEstado(); }

    @Override
    protected String extrairCidadaoAlvo(OrdemTrabalho objeto) { return objeto.getCidadaoOrigem(); }

    @Override
    protected Node construirPainelDetalhes(OrdemTrabalho item) {
        return PainelDetalhesRegisto.construir("ORDEM_TRABALHO", item.getId());
    }

    @Override
    protected void configurarColunas(TableView<OrdemTrabalho> tabela) {
        tabela.getColumns().setAll(java.util.List.of(
                coluna("ID", o -> String.valueOf(o.getId())),
                coluna("Origem", o -> o.getOrigemTipo() + "-" + String.format("%06d", o.getOrigemId())),
                coluna("Departamento", OrdemTrabalho::getDepartamento),
                coluna("Responsável", o -> o.getResponsavel().isBlank() ? "(por atribuir)" : o.getResponsavel()),
                coluna("Zona", OrdemTrabalho::getZona),
                coluna("Estado", OrdemTrabalho::getEstado),
                coluna("Prioridade", OrdemTrabalho::getPrioridade),
                coluna("Data", OrdemTrabalho::getDataCriacao),
                coluna("Antes/Depois", o -> (!o.getFotoAntes().isBlank() ? "Antes " : "") + (!o.getFotoDepois().isBlank() ? "Depois" : ""))
        ));
    }

    private TextField campoOrigemTipo, campoOrigemId, campoCidadao, campoDepartamento, campoResponsavel;
    private TextField campoZona, campoData, campoMateriais, campoFotoAntes, campoFotoDepois;
    private TextArea campoTarefa;
    private ComboBox<String> comboEstado, comboPrioridade;

    @Override
    protected GridPane construirFormulario(OrdemTrabalho existente) {
        GridPane grid = new GridPane();
        campoOrigemTipo = new TextField(existente != null ? existente.getOrigemTipo() : "MANUAL");
        campoOrigemId = new TextField(existente != null ? String.valueOf(existente.getOrigemId()) : "0");
        campoCidadao = new TextField(existente != null ? existente.getCidadaoOrigem() : "");
        campoDepartamento = new TextField(existente != null ? existente.getDepartamento() : "");
        campoResponsavel = new TextField(existente != null ? existente.getResponsavel() : "");
        campoZona = new TextField(existente != null ? existente.getZona() : "");
        campoTarefa = new TextArea(existente != null ? existente.getTarefa() : "");
        campoTarefa.setPrefRowCount(3);
        comboEstado = new ComboBox<>(FXCollections.observableArrayList("Planeada", "Em execução", "Concluída", "Cancelada"));
        comboEstado.setValue(existente != null ? existente.getEstado() : "Planeada");
        comboPrioridade = new ComboBox<>(FXCollections.observableArrayList("Baixa", "Média", "Alta"));
        comboPrioridade.setValue(existente != null ? existente.getPrioridade() : "Média");
        campoData = new TextField(existente != null ? existente.getDataCriacao() : LocalDate.now().toString());
        campoMateriais = new TextField(existente != null ? existente.getMateriais() : "");
        campoFotoAntes = new TextField(existente != null ? existente.getFotoAntes() : "");
        campoFotoDepois = new TextField(existente != null ? existente.getFotoDepois() : "");
        Button botaoAntes = new Button("Escolher...");
        botaoAntes.setOnAction(e -> escolherFoto(campoFotoAntes));
        Button botaoDepois = new Button("Escolher...");
        botaoDepois.setOnAction(e -> escolherFoto(campoFotoDepois));

        grid.addRow(0, new Label("Origem tipo:"), campoOrigemTipo);
        grid.addRow(1, new Label("Origem ID:"), campoOrigemId);
        grid.addRow(2, new Label("Cidadão origem:"), campoCidadao);
        grid.addRow(3, new Label("Departamento:"), campoDepartamento);
        grid.addRow(4, new Label("Responsável:"), campoResponsavel);
        grid.addRow(5, new Label("Zona:"), campoZona);
        grid.addRow(6, new Label("Tarefa:"), campoTarefa);
        grid.addRow(7, new Label("Estado:"), comboEstado);
        grid.addRow(8, new Label("Prioridade:"), comboPrioridade);
        grid.addRow(9, new Label("Data:"), campoData);
        grid.addRow(10, new Label("Materiais:"), campoMateriais);
        grid.addRow(11, new Label("Foto antes:"), new HBox(8, campoFotoAntes, botaoAntes));
        grid.addRow(12, new Label("Foto depois:"), new HBox(8, campoFotoDepois, botaoDepois));
        return grid;
    }

    @Override
    protected OrdemTrabalho obterDoFormulario(OrdemTrabalho existente) {
        int id = existente != null ? existente.getId() : repositorio.proximoId(OrdemTrabalho::getId);
        return new OrdemTrabalho(id, campoOrigemTipo.getText(), Integer.parseInt(campoOrigemId.getText()),
                campoCidadao.getText(), campoDepartamento.getText(), campoResponsavel.getText(), campoZona.getText(),
                campoTarefa.getText(), comboEstado.getValue(), comboPrioridade.getValue(), campoData.getText(),
                campoMateriais.getText(), campoFotoAntes.getText(), campoFotoDepois.getText());
    }

    private void escolherFoto(TextField destino) {
        FileChooser seletor = new FileChooser();
        seletor.setTitle("Escolher foto");
        seletor.getExtensionFilters().add(new FileChooser.ExtensionFilter("Imagens", "*.png", "*.jpg", "*.jpeg"));
        File ficheiro = seletor.showOpenDialog(getScene() != null ? getScene().getWindow() : null);
        if (ficheiro != null) {
            destino.setText(ficheiro.getAbsolutePath());
        }
    }
}
