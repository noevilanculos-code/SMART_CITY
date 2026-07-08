package ui;

import core.RepositorioFicheiro;
import javafx.collections.FXCollections;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import model.ConsultaPublica;
import model.VotoConsulta;

import java.time.LocalDate;

public class PainelConsultasPublicas extends PainelCRUD<ConsultaPublica> {

    public PainelConsultasPublicas() {
        super(new RepositorioFicheiro<>("consultas_publicas.txt", ConsultaPublica::paraLinha, ConsultaPublica::fromLinha));
    }

    @Override
    protected String getTitulo() { return "Consultas Públicas e Referendos Locais"; }

    @Override
    protected void configurarColunas(TableView<ConsultaPublica> tabela) {
        tabela.getColumns().setAll(java.util.List.of(
                coluna("ID", c -> String.valueOf(c.getId())),
                coluna("Título", ConsultaPublica::getTitulo),
                coluna("Pergunta", ConsultaPublica::getPergunta),
                coluna("Bairro alvo", ConsultaPublica::getBairroAlvo),
                coluna("Prazo", ConsultaPublica::getPrazo),
                coluna("Estado", ConsultaPublica::getEstado),
                coluna("Sim", c -> String.valueOf(contarVotos(c.getId(), "SIM"))),
                coluna("Não", c -> String.valueOf(contarVotos(c.getId(), "NÃO")))
        ));
    }

    private TextField campoTitulo, campoBairro, campoPrazo;
    private TextArea campoPergunta;
    private ComboBox<String> comboEstado;

    @Override
    protected GridPane construirFormulario(ConsultaPublica existente) {
        GridPane grid = new GridPane();
        campoTitulo = new TextField(existente != null ? existente.getTitulo() : "");
        campoPergunta = new TextArea(existente != null ? existente.getPergunta() : "");
        campoPergunta.setPrefRowCount(3);
        campoBairro = new TextField(existente != null ? existente.getBairroAlvo() : "Todos");
        campoPrazo = new TextField(existente != null ? existente.getPrazo() : LocalDate.now().plusDays(7).toString());
        comboEstado = new ComboBox<>(FXCollections.observableArrayList("Aberta", "Encerrada", "Cancelada"));
        comboEstado.setValue(existente != null ? existente.getEstado() : "Aberta");

        grid.addRow(0, new Label("Título:"), campoTitulo);
        grid.addRow(1, new Label("Pergunta:"), campoPergunta);
        grid.addRow(2, new Label("Bairro alvo:"), campoBairro);
        grid.addRow(3, new Label("Prazo:"), campoPrazo);
        grid.addRow(4, new Label("Estado:"), comboEstado);
        return grid;
    }

    @Override
    protected ConsultaPublica obterDoFormulario(ConsultaPublica existente) {
        int id = existente != null ? existente.getId() : repositorio.proximoId(ConsultaPublica::getId);
        return new ConsultaPublica(id, campoTitulo.getText(), campoPergunta.getText(), campoBairro.getText(),
                campoPrazo.getText(), comboEstado.getValue());
    }

    private long contarVotos(int consultaId, String voto) {
        RepositorioFicheiro<VotoConsulta> repoVotos =
                new RepositorioFicheiro<>("votos_consulta.txt", VotoConsulta::paraLinha, VotoConsulta::fromLinha);
        return repoVotos.listarTodos().stream()
                .filter(v -> v.getConsultaId() == consultaId && voto.equalsIgnoreCase(v.getVoto()))
                .count();
    }
}
