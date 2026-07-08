package ui;

import core.RepositorioFicheiro;
import javafx.collections.FXCollections;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import model.ObraPublica;

import java.time.LocalDate;

public class PainelObras extends PainelCRUD<ObraPublica> {

    public PainelObras() {
        super(new RepositorioFicheiro<>("obras.txt", ObraPublica::paraLinha, ObraPublica::fromLinha));
    }

    @Override
    protected String getTitulo() { return "Obras Públicas"; }

    @Override
    protected void configurarColunas(TableView<ObraPublica> tabela) {
        tabela.getColumns().setAll(java.util.List.of(
                coluna("ID", o -> String.valueOf(o.getId())),
                coluna("Nome", ObraPublica::getNome),
                coluna("Localização", ObraPublica::getLocalizacao),
                coluna("Responsável", ObraPublica::getResponsavel),
                coluna("Estado", ObraPublica::getEstado),
                coluna("Orçamento (MT)", o -> String.format("%.2f", o.getOrcamento())),
                coluna("Início", ObraPublica::getDataInicio),
                coluna("Fim Previsto", ObraPublica::getDataFimPrevista)
        ));
    }

    private TextField campoNome, campoLocalizacao, campoResponsavel, campoOrcamento, campoDataInicio, campoDataFim;
    private ComboBox<String> comboEstado;

    @Override
    protected GridPane construirFormulario(ObraPublica existente) {
        GridPane grid = new GridPane();
        campoNome = new TextField(existente != null ? existente.getNome() : "");
        campoLocalizacao = new TextField(existente != null ? existente.getLocalizacao() : "");
        campoResponsavel = new TextField(existente != null ? existente.getResponsavel() : "");
        comboEstado = new ComboBox<>(FXCollections.observableArrayList("Planeada", "Em curso", "Concluída"));
        comboEstado.setValue(existente != null ? existente.getEstado() : "Planeada");
        campoOrcamento = new TextField(existente != null ? String.valueOf(existente.getOrcamento()) : "0.0");
        campoDataInicio = new TextField(existente != null ? existente.getDataInicio() : LocalDate.now().toString());
        campoDataFim = new TextField(existente != null ? existente.getDataFimPrevista() : "-");

        grid.addRow(0, new Label("Nome da Obra:"), campoNome);
        grid.addRow(1, new Label("Localização:"), campoLocalizacao);
        grid.addRow(2, new Label("Responsável:"), campoResponsavel);
        grid.addRow(3, new Label("Estado:"), comboEstado);
        grid.addRow(4, new Label("Orçamento (MT):"), campoOrcamento);
        grid.addRow(5, new Label("Data de Início (AAAA-MM-DD):"), campoDataInicio);
        grid.addRow(6, new Label("Fim Previsto:"), campoDataFim);
        return grid;
    }

    @Override
    protected ObraPublica obterDoFormulario(ObraPublica existente) {
        int id = existente != null ? existente.getId() : repositorio.proximoId(ObraPublica::getId);
        double orcamento = Double.parseDouble(campoOrcamento.getText().replace(",", "."));
        return new ObraPublica(id, campoNome.getText(), campoLocalizacao.getText(), campoResponsavel.getText(),
                comboEstado.getValue(), orcamento, campoDataInicio.getText(), campoDataFim.getText());
    }
}
