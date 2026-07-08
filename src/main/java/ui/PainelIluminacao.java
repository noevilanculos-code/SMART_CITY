package ui;

import core.RepositorioFicheiro;
import javafx.collections.FXCollections;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import model.Iluminacao;

import java.time.LocalDate;

public class PainelIluminacao extends PainelCRUD<Iluminacao> {

    public PainelIluminacao() {
        super(new RepositorioFicheiro<>("iluminacao.txt", Iluminacao::paraLinha, Iluminacao::fromLinha));
    }

    @Override
    protected String getTitulo() { return "Iluminação Pública"; }

    @Override
    protected void configurarColunas(TableView<Iluminacao> tabela) {
        tabela.getColumns().setAll(java.util.List.of(
                coluna("ID", i -> String.valueOf(i.getId())),
                coluna("Localização", Iluminacao::getLocalizacao),
                coluna("Estado do Poste", Iluminacao::getEstadoPoste),
                coluna("Data do Reporte", Iluminacao::getDataReporte),
                coluna("Resolvido", i -> i.isResolvido() ? "Sim" : "Não")
        ));
    }

    private TextField campoLocalizacao, campoData;
    private ComboBox<String> comboEstado;
    private CheckBox checkResolvido;

    @Override
    protected GridPane construirFormulario(Iluminacao existente) {
        GridPane grid = new GridPane();
        campoLocalizacao = new TextField(existente != null ? existente.getLocalizacao() : "");
        comboEstado = new ComboBox<>(FXCollections.observableArrayList("Funcional", "Avariado"));
        comboEstado.setValue(existente != null ? existente.getEstadoPoste() : "Avariado");
        campoData = new TextField(existente != null ? existente.getDataReporte() : LocalDate.now().toString());
        checkResolvido = new CheckBox("Resolvido");
        checkResolvido.setSelected(existente != null && existente.isResolvido());

        grid.addRow(0, new Label("Localização:"), campoLocalizacao);
        grid.addRow(1, new Label("Estado do Poste:"), comboEstado);
        grid.addRow(2, new Label("Data do Reporte (AAAA-MM-DD):"), campoData);
        grid.addRow(3, new Label(""), checkResolvido);
        return grid;
    }

    @Override
    protected Iluminacao obterDoFormulario(Iluminacao existente) {
        int id = existente != null ? existente.getId() : repositorio.proximoId(Iluminacao::getId);
        return new Iluminacao(id, campoLocalizacao.getText(), comboEstado.getValue(), campoData.getText(), checkResolvido.isSelected());
    }
}
