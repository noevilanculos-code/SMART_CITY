package ui;

import core.RepositorioFicheiro;
import javafx.collections.FXCollections;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import model.Emergencia;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class PainelEmergencias extends PainelCRUD<Emergencia> {

    private static final DateTimeFormatter FORMATO = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    public PainelEmergencias() {
        super(new RepositorioFicheiro<>("emergencias.txt", Emergencia::paraLinha, Emergencia::fromLinha));
    }

    @Override
    protected String getTitulo() { return "Emergências"; }

    @Override
    protected void configurarColunas(TableView<Emergencia> tabela) {
        tabela.getColumns().setAll(java.util.List.of(
                coluna("ID", e -> String.valueOf(e.getId())),
                coluna("Tipo", Emergencia::getTipo),
                coluna("Localização", Emergencia::getLocalizacao),
                coluna("Nível de Urgência", Emergencia::getNivelUrgencia),
                coluna("Estado", Emergencia::getEstado),
                coluna("Data/Hora", Emergencia::getDataHora)
        ));
    }

    private ComboBox<String> comboTipo, comboUrgencia, comboEstado;
    private TextField campoLocalizacao, campoDescricao, campoDataHora;

    @Override
    protected GridPane construirFormulario(Emergencia existente) {
        GridPane grid = new GridPane();
        comboTipo = new ComboBox<>(FXCollections.observableArrayList("Incêndio", "Inundação", "Acidente", "Saúde", "Outro"));
        comboTipo.setValue(existente != null ? existente.getTipo() : "Acidente");
        campoLocalizacao = new TextField(existente != null ? existente.getLocalizacao() : "");
        campoDescricao = new TextField(existente != null ? existente.getDescricao() : "");
        comboUrgencia = new ComboBox<>(FXCollections.observableArrayList("Baixo", "Médio", "Alto", "Crítico"));
        comboUrgencia.setValue(existente != null ? existente.getNivelUrgencia() : "Médio");
        comboEstado = new ComboBox<>(FXCollections.observableArrayList("Reportada", "Em atendimento", "Resolvida"));
        comboEstado.setValue(existente != null ? existente.getEstado() : "Reportada");
        campoDataHora = new TextField(existente != null ? existente.getDataHora() : LocalDateTime.now().format(FORMATO));

        grid.addRow(0, new Label("Tipo:"), comboTipo);
        grid.addRow(1, new Label("Localização:"), campoLocalizacao);
        grid.addRow(2, new Label("Descrição:"), campoDescricao);
        grid.addRow(3, new Label("Nível de Urgência:"), comboUrgencia);
        grid.addRow(4, new Label("Estado:"), comboEstado);
        grid.addRow(5, new Label("Data/Hora (AAAA-MM-DD HH:MM):"), campoDataHora);
        return grid;
    }

    @Override
    protected Emergencia obterDoFormulario(Emergencia existente) {
        int id = existente != null ? existente.getId() : repositorio.proximoId(Emergencia::getId);
        return new Emergencia(id, comboTipo.getValue(), campoLocalizacao.getText(), campoDescricao.getText(),
                comboUrgencia.getValue(), comboEstado.getValue(), campoDataHora.getText());
    }
}
