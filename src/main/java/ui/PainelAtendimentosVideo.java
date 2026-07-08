package ui;

import core.RepositorioFicheiro;
import javafx.collections.FXCollections;
import javafx.scene.Node;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.CheckBox;
import javafx.scene.layout.GridPane;
import model.AtendimentoVideo;

import java.time.LocalDate;

public class PainelAtendimentosVideo extends PainelCRUD<AtendimentoVideo> {

    public PainelAtendimentosVideo() {
        super(new RepositorioFicheiro<>("atendimentos_video.txt", AtendimentoVideo::paraLinha, AtendimentoVideo::fromLinha));
    }

    @Override
    protected String getTitulo() { return "Balcão Único por Vídeo"; }

    @Override
    protected String getTipoRegistoParaHistorico() { return "ATENDIMENTO_VIDEO"; }

    @Override
    protected int getIdDoRegisto(AtendimentoVideo objeto) { return objeto.getId(); }

    @Override
    protected String extrairEstado(AtendimentoVideo objeto) { return objeto.getEstado(); }

    @Override
    protected String extrairCidadaoAlvo(AtendimentoVideo objeto) { return objeto.getCidadaoNome(); }

    @Override
    protected Node construirPainelDetalhes(AtendimentoVideo item) {
        return PainelDetalhesRegisto.construir("ATENDIMENTO_VIDEO", item.getId());
    }

    @Override
    protected void configurarColunas(TableView<AtendimentoVideo> tabela) {
        tabela.getColumns().setAll(java.util.List.of(
                coluna("ID", a -> String.valueOf(a.getId())),
                coluna("Cidadão", AtendimentoVideo::getCidadaoNome),
                coluna("Assunto", AtendimentoVideo::getAssunto),
                coluna("Idioma", AtendimentoVideo::getIdioma),
                coluna("Língua Gestual", a -> a.isLinguaGestual() ? "Sim" : "Não"),
                coluna("Estado", AtendimentoVideo::getEstado),
                coluna("Agendado", AtendimentoVideo::getDataAgendada),
                coluna("Link", AtendimentoVideo::getLink)
        ));
    }

    private TextField campoCidadao, campoDataPedido, campoDataAgendada, campoLink;
    private TextArea campoAssunto, campoObservacoes;
    private ComboBox<String> comboIdioma, comboEstado;
    private CheckBox checkLinguaGestual;

    @Override
    protected GridPane construirFormulario(AtendimentoVideo existente) {
        GridPane grid = new GridPane();
        campoCidadao = new TextField(existente != null ? existente.getCidadaoNome() : "");
        campoAssunto = new TextArea(existente != null ? existente.getAssunto() : "");
        campoAssunto.setPrefRowCount(3);
        comboIdioma = new ComboBox<>(FXCollections.observableArrayList("Português", "English", "Français", "Changana", "Sena", "Outro"));
        comboIdioma.setValue(existente != null ? existente.getIdioma() : "Português");
        checkLinguaGestual = new CheckBox("Precisa de intérprete de Língua Gestual");
        checkLinguaGestual.setSelected(existente != null && existente.isLinguaGestual());
        campoDataPedido = new TextField(existente != null ? existente.getDataPedido() : LocalDate.now().toString());
        campoDataAgendada = new TextField(existente != null ? existente.getDataAgendada() : "-");
        comboEstado = new ComboBox<>(FXCollections.observableArrayList("Solicitado", "Agendado", "Atendido", "Cancelado"));
        comboEstado.setValue(existente != null ? existente.getEstado() : "Solicitado");
        campoLink = new TextField(existente != null ? existente.getLink() : "");
        campoObservacoes = new TextArea(existente != null ? existente.getObservacoes() : "");
        campoObservacoes.setPrefRowCount(2);

        grid.addRow(0, new Label("Cidadão:"), campoCidadao);
        grid.addRow(1, new Label("Assunto:"), campoAssunto);
        grid.addRow(2, new Label("Idioma:"), comboIdioma);
        grid.addRow(3, new Label("Acessibilidade:"), checkLinguaGestual);
        grid.addRow(4, new Label("Data pedido:"), campoDataPedido);
        grid.addRow(5, new Label("Data agendada:"), campoDataAgendada);
        grid.addRow(6, new Label("Estado:"), comboEstado);
        grid.addRow(7, new Label("Link de vídeo:"), campoLink);
        grid.addRow(8, new Label("Observações:"), campoObservacoes);
        return grid;
    }

    @Override
    protected AtendimentoVideo obterDoFormulario(AtendimentoVideo existente) {
        int id = existente != null ? existente.getId() : repositorio.proximoId(AtendimentoVideo::getId);
        return new AtendimentoVideo(id, campoCidadao.getText(), campoAssunto.getText(), comboIdioma.getValue(),
                checkLinguaGestual.isSelected(), campoDataPedido.getText(), campoDataAgendada.getText(),
                comboEstado.getValue(), campoLink.getText(), campoObservacoes.getText());
    }
}
