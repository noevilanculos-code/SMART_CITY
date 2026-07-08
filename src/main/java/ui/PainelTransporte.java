package ui;

import core.RepositorioFicheiro;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import model.Transporte;

public class PainelTransporte extends PainelCRUD<Transporte> {

    public PainelTransporte() {
        super(new RepositorioFicheiro<>("transporte.txt", Transporte::paraLinha, Transporte::fromLinha));
    }

    @Override
    protected String getTitulo() { return "Transporte Urbano"; }

    @Override
    protected void configurarColunas(TableView<Transporte> tabela) {
        tabela.getColumns().setAll(java.util.List.of(
                coluna("ID", t -> String.valueOf(t.getId())),
                coluna("Rota", Transporte::getRota),
                coluna("Motorista", Transporte::getMotorista),
                coluna("Matrícula", Transporte::getMatricula),
                coluna("Horário de Partida", Transporte::getHorarioPartida),
                coluna("Capacidade", t -> String.valueOf(t.getCapacidade()))
        ));
    }

    private TextField campoRota, campoMotorista, campoMatricula, campoHorario, campoCapacidade;

    @Override
    protected GridPane construirFormulario(Transporte existente) {
        GridPane grid = new GridPane();
        campoRota = new TextField(existente != null ? existente.getRota() : "");
        campoMotorista = new TextField(existente != null ? existente.getMotorista() : "");
        campoMatricula = new TextField(existente != null ? existente.getMatricula() : "");
        campoHorario = new TextField(existente != null ? existente.getHorarioPartida() : "06:00");
        campoCapacidade = new TextField(existente != null ? String.valueOf(existente.getCapacidade()) : "30");

        grid.addRow(0, new Label("Rota:"), campoRota);
        grid.addRow(1, new Label("Motorista:"), campoMotorista);
        grid.addRow(2, new Label("Matrícula do Veículo:"), campoMatricula);
        grid.addRow(3, new Label("Horário de Partida:"), campoHorario);
        grid.addRow(4, new Label("Capacidade (nº de lugares):"), campoCapacidade);
        return grid;
    }

    @Override
    protected Transporte obterDoFormulario(Transporte existente) {
        int id = existente != null ? existente.getId() : repositorio.proximoId(Transporte::getId);
        int capacidade = Integer.parseInt(campoCapacidade.getText().trim());
        return new Transporte(id, campoRota.getText(), campoMotorista.getText(), campoMatricula.getText(),
                campoHorario.getText(), capacidade);
    }
}
