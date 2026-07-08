package ui;

import core.RepositorioFicheiro;
import javafx.collections.FXCollections;
import javafx.scene.Node;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import model.RequerimentoMunicipal;

import java.time.LocalDate;

public class PainelRequerimentosMunicipais extends PainelCRUD<RequerimentoMunicipal> {

    public PainelRequerimentosMunicipais() {
        super(new RepositorioFicheiro<>("requerimentos.txt", RequerimentoMunicipal::paraLinha, RequerimentoMunicipal::fromLinha));
    }

    @Override
    protected String getTitulo() { return "Balcão Único — Requerimentos Municipais"; }

    @Override
    protected String getTipoRegistoParaHistorico() { return "REQUERIMENTO"; }

    @Override
    protected int getIdDoRegisto(RequerimentoMunicipal objeto) { return objeto.getId(); }

    @Override
    protected String extrairEstado(RequerimentoMunicipal objeto) { return objeto.getEstado(); }

    @Override
    protected String extrairCidadaoAlvo(RequerimentoMunicipal objeto) { return objeto.getCidadaoNome(); }

    @Override
    protected Node construirPainelDetalhes(RequerimentoMunicipal item) {
        return PainelDetalhesRegisto.construir("REQUERIMENTO", item.getId());
    }

    @Override
    protected void configurarColunas(TableView<RequerimentoMunicipal> tabela) {
        tabela.getColumns().setAll(java.util.List.of(
                coluna("ID", r -> String.valueOf(r.getId())),
                coluna("Cidadão", RequerimentoMunicipal::getCidadaoNome),
                coluna("Serviço", RequerimentoMunicipal::getServico),
                coluna("Departamento", RequerimentoMunicipal::getDepartamento),
                coluna("Prioridade", RequerimentoMunicipal::getPrioridade),
                coluna("Estado", RequerimentoMunicipal::getEstado),
                coluna("Data Pedido", RequerimentoMunicipal::getDataPedido),
                coluna("Prazo", RequerimentoMunicipal::getDataLimite),
                coluna("Responsável", r -> r.getResponsavel().isBlank() ? "(por atribuir)" : r.getResponsavel())
        ));
    }

    private TextField campoCidadao, campoServico, campoDocumentos, campoDataPedido, campoDataLimite, campoResponsavel;
    private TextArea campoDescricao, campoObservacoes;
    private ComboBox<String> comboDepartamento, comboPrioridade, comboEstado;

    @Override
    protected GridPane construirFormulario(RequerimentoMunicipal existente) {
        GridPane grid = new GridPane();
        campoCidadao = new TextField(existente != null ? existente.getCidadaoNome() : "");
        campoServico = new TextField(existente != null ? existente.getServico() : "");
        campoDescricao = new TextArea(existente != null ? existente.getDescricao() : "");
        campoDescricao.setPrefRowCount(3);
        campoDocumentos = new TextField(existente != null ? existente.getDocumentos() : "");
        comboDepartamento = new ComboBox<>(FXCollections.observableArrayList(
                "Atendimento Geral", "Licenciamento", "Obras Públicas", "Recolha de Lixo",
                "Espaços Verdes", "Apoio Social", "Finanças", "Fiscalização", "Transporte Urbano"
        ));
        comboDepartamento.setEditable(true);
        comboDepartamento.setValue(existente != null ? existente.getDepartamento() : "Atendimento Geral");
        comboPrioridade = new ComboBox<>(FXCollections.observableArrayList("Baixa", "Média", "Alta"));
        comboPrioridade.setValue(existente != null ? existente.getPrioridade() : "Média");
        comboEstado = new ComboBox<>(FXCollections.observableArrayList(
                "Submetido", "Em análise", "Aguardando documentos", "Encaminhado", "Concluído", "Rejeitado"
        ));
        comboEstado.setValue(existente != null ? existente.getEstado() : "Submetido");
        campoDataPedido = new TextField(existente != null ? existente.getDataPedido() : LocalDate.now().toString());
        campoDataLimite = new TextField(existente != null ? existente.getDataLimite() : LocalDate.now().plusDays(7).toString());
        campoResponsavel = new TextField(existente != null ? existente.getResponsavel() : "");
        campoObservacoes = new TextArea(existente != null ? existente.getObservacoes() : "");
        campoObservacoes.setPrefRowCount(3);

        grid.addRow(0, new Label("Cidadão:"), campoCidadao);
        grid.addRow(1, new Label("Serviço:"), campoServico);
        grid.addRow(2, new Label("Descrição:"), campoDescricao);
        grid.addRow(3, new Label("Documentos:"), campoDocumentos);
        grid.addRow(4, new Label("Departamento:"), comboDepartamento);
        grid.addRow(5, new Label("Prioridade:"), comboPrioridade);
        grid.addRow(6, new Label("Estado:"), comboEstado);
        grid.addRow(7, new Label("Data pedido:"), campoDataPedido);
        grid.addRow(8, new Label("Prazo:"), campoDataLimite);
        grid.addRow(9, new Label("Responsável:"), campoResponsavel);
        grid.addRow(10, new Label("Observações:"), campoObservacoes);
        return grid;
    }

    @Override
    protected RequerimentoMunicipal obterDoFormulario(RequerimentoMunicipal existente) {
        int id = existente != null ? existente.getId() : repositorio.proximoId(RequerimentoMunicipal::getId);
        return new RequerimentoMunicipal(id, campoCidadao.getText(), campoServico.getText(),
                campoDescricao.getText(), campoDocumentos.getText(), comboDepartamento.getValue(),
                comboPrioridade.getValue(), comboEstado.getValue(), campoDataPedido.getText(),
                campoDataLimite.getText(), campoResponsavel.getText(), campoObservacoes.getText());
    }
}
