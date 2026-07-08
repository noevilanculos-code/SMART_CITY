package ui;

import core.Auditoria;
import core.Notificador;
import core.RepositorioFicheiro;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import model.RegistoVulneravel;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.stream.Collectors;

public class PainelApoioSocial extends PainelCRUD<RegistoVulneravel> {

    public PainelApoioSocial() {
        super(new RepositorioFicheiro<>("vulneraveis.txt", RegistoVulneravel::paraLinha, RegistoVulneravel::fromLinha));

        Button botaoAlertas = new Button("Gerar Alertas de Bem-Estar");
        botaoAlertas.setOnAction(e -> gerarAlertas());
        Node rodapeCrud = getBottom();
        VBox rodape = new VBox(8, rodapeCrud, new HBox(10, botaoAlertas));
        rodape.setPadding(new Insets(0, 10, 10, 10));
        setBottom(rodape);
    }

    @Override
    protected String getTitulo() { return "Testamento Vital Municipal e Apoio Social Ativo"; }

    @Override
    protected String getTipoRegistoParaHistorico() { return "APOIO_SOCIAL"; }

    @Override
    protected int getIdDoRegisto(RegistoVulneravel objeto) { return objeto.getId(); }

    @Override
    protected String extrairEstado(RegistoVulneravel objeto) { return objeto.getEstadoBemEstar(); }

    @Override
    protected String extrairCidadaoAlvo(RegistoVulneravel objeto) { return objeto.getCidadaoNome(); }

    @Override
    protected Node construirPainelDetalhes(RegistoVulneravel item) {
        return PainelDetalhesRegisto.construir("APOIO_SOCIAL", item.getId());
    }

    @Override
    protected void configurarColunas(TableView<RegistoVulneravel> tabela) {
        tabela.getColumns().setAll(java.util.List.of(
                coluna("ID", r -> String.valueOf(r.getId())),
                coluna("Cidadão", RegistoVulneravel::getCidadaoNome),
                coluna("Morada", RegistoVulneravel::getMorada),
                coluna("Contacto Emergência", RegistoVulneravel::getContactoEmergencia),
                coluna("Condição", RegistoVulneravel::getCondicao),
                coluna("Última Interação", RegistoVulneravel::getUltimaInteracao),
                coluna("Consumo 24h", r -> r.isConsumoServicos24h() ? "Sim" : "Não"),
                coluna("Estado", RegistoVulneravel::getEstadoBemEstar)
        ));
    }

    private TextField campoCidadao, campoMorada, campoContacto, campoPreferencia, campoUltimaInteracao;
    private ComboBox<String> comboCondicao, comboEstado;
    private CheckBox checkConsumo;
    private TextArea campoObservacoes;

    @Override
    protected GridPane construirFormulario(RegistoVulneravel existente) {
        GridPane grid = new GridPane();
        campoCidadao = new TextField(existente != null ? existente.getCidadaoNome() : "");
        campoMorada = new TextField(existente != null ? existente.getMorada() : "");
        campoContacto = new TextField(existente != null ? existente.getContactoEmergencia() : "");
        comboCondicao = new ComboBox<>(FXCollections.observableArrayList(
                "Idoso vive sozinho", "Pessoa com deficiência", "Doença crónica", "Cuidador principal ausente", "Outro"
        ));
        comboCondicao.setValue(existente != null ? existente.getCondicao() : "Idoso vive sozinho");
        campoPreferencia = new TextField(existente != null ? existente.getPreferenciaAtendimento() : "");
        campoUltimaInteracao = new TextField(existente != null ? existente.getUltimaInteracao() : LocalDate.now().toString());
        checkConsumo = new CheckBox("Houve consumo/interação nas últimas 24h");
        checkConsumo.setSelected(existente == null || existente.isConsumoServicos24h());
        comboEstado = new ComboBox<>(FXCollections.observableArrayList("Monitorizado", "Alerta gerado", "Em visita", "Resolvido", "Inativo"));
        comboEstado.setValue(existente != null ? existente.getEstadoBemEstar() : "Monitorizado");
        campoObservacoes = new TextArea(existente != null ? existente.getObservacoes() : "");
        campoObservacoes.setPrefRowCount(3);

        grid.addRow(0, new Label("Cidadão:"), campoCidadao);
        grid.addRow(1, new Label("Morada:"), campoMorada);
        grid.addRow(2, new Label("Contacto emergência:"), campoContacto);
        grid.addRow(3, new Label("Condição:"), comboCondicao);
        grid.addRow(4, new Label("Preferência:"), campoPreferencia);
        grid.addRow(5, new Label("Última interação:"), campoUltimaInteracao);
        grid.addRow(6, new Label("Sinal 24h:"), checkConsumo);
        grid.addRow(7, new Label("Estado:"), comboEstado);
        grid.addRow(8, new Label("Observações:"), campoObservacoes);
        return grid;
    }

    @Override
    protected RegistoVulneravel obterDoFormulario(RegistoVulneravel existente) {
        int id = existente != null ? existente.getId() : repositorio.proximoId(RegistoVulneravel::getId);
        return new RegistoVulneravel(id, campoCidadao.getText(), campoMorada.getText(), campoContacto.getText(),
                comboCondicao.getValue(), campoPreferencia.getText(), campoUltimaInteracao.getText(),
                checkConsumo.isSelected(), comboEstado.getValue(), campoObservacoes.getText());
    }

    private void gerarAlertas() {
        List<RegistoVulneravel> lista = repositorio.listarTodos();
        List<RegistoVulneravel> actualizada = lista.stream().map(r -> {
            if (precisaAlerta(r) && !"Alerta gerado".equalsIgnoreCase(r.getEstadoBemEstar())) {
                Notificador.notificarCidadao(r.getCidadaoNome(),
                        "O município gerou um alerta de bem-estar para o seu registo de apoio social. A equipa poderá contactar o contacto de emergência.");
                Auditoria.registar("ALERTA_BEM_ESTAR", "Alerta social gerado para " + r.getCidadaoNome());
                return new RegistoVulneravel(r.getId(), r.getCidadaoNome(), r.getMorada(), r.getContactoEmergencia(),
                        r.getCondicao(), r.getPreferenciaAtendimento(), r.getUltimaInteracao(),
                        r.isConsumoServicos24h(), "Alerta gerado", r.getObservacoes());
            }
            return r;
        }).collect(Collectors.toList());
        repositorio.guardarTodos(actualizada);
        carregarDados();
        mostrarAviso("Alertas avaliados com sucesso.");
    }

    private boolean precisaAlerta(RegistoVulneravel registo) {
        if (!registo.isConsumoServicos24h()) {
            return true;
        }
        try {
            LocalDate ultima = LocalDate.parse(registo.getUltimaInteracao());
            return ultima.isBefore(LocalDate.now().minusDays(1));
        } catch (DateTimeParseException e) {
            return true;
        }
    }
}
