package ui;

import core.RepositorioFicheiro;
import javafx.collections.FXCollections;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import model.RecolhaLixo;

public class PainelLixo extends PainelCRUD<RecolhaLixo> {

    public PainelLixo() {
        super(new RepositorioFicheiro<>("lixo.txt", RecolhaLixo::paraLinha, RecolhaLixo::fromLinha));
    }

    @Override
    protected String getTitulo() { return "Recolha de Lixo"; }

    @Override
    protected void configurarColunas(TableView<RecolhaLixo> tabela) {
        tabela.getColumns().setAll(java.util.List.of(
                coluna("ID", r -> String.valueOf(r.getId())),
                coluna("Bairro", RecolhaLixo::getBairro),
                coluna("Dia da Semana", RecolhaLixo::getDiaSemana),
                coluna("Hora", RecolhaLixo::getHora),
                coluna("Estado", RecolhaLixo::getEstado)
        ));
    }

    private TextField campoBairro, campoHora;
    private ComboBox<String> comboDia, comboEstado;

    @Override
    protected GridPane construirFormulario(RecolhaLixo existente) {
        GridPane grid = new GridPane();
        campoBairro = new TextField(existente != null ? existente.getBairro() : "");
        comboDia = new ComboBox<>(FXCollections.observableArrayList(
                "Segunda", "Terça", "Quarta", "Quinta", "Sexta", "Sábado", "Domingo"));
        comboDia.setValue(existente != null ? existente.getDiaSemana() : "Segunda");
        campoHora = new TextField(existente != null ? existente.getHora() : "08:00");
        comboEstado = new ComboBox<>(FXCollections.observableArrayList("Agendada", "Realizada", "Atrasada"));
        comboEstado.setValue(existente != null ? existente.getEstado() : "Agendada");

        grid.addRow(0, new Label("Bairro:"), campoBairro);
        grid.addRow(1, new Label("Dia da Semana:"), comboDia);
        grid.addRow(2, new Label("Hora:"), campoHora);
        grid.addRow(3, new Label("Estado:"), comboEstado);
        return grid;
    }

    @Override
    protected RecolhaLixo obterDoFormulario(RecolhaLixo existente) {
        int id = existente != null ? existente.getId() : repositorio.proximoId(RecolhaLixo::getId);
        return new RecolhaLixo(id, campoBairro.getText(), comboDia.getValue(), campoHora.getText(), comboEstado.getValue());
    }
}
