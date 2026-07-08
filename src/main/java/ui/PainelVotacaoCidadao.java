package ui;

import core.Auditoria;
import core.RepositorioFicheiro;
import core.Sessao;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import model.ConsultaPublica;
import model.VotoConsulta;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

public class PainelVotacaoCidadao extends BorderPane {

    private final RepositorioFicheiro<ConsultaPublica> repoConsultas =
            new RepositorioFicheiro<>("consultas_publicas.txt", ConsultaPublica::paraLinha, ConsultaPublica::fromLinha);
    private final RepositorioFicheiro<VotoConsulta> repoVotos =
            new RepositorioFicheiro<>("votos_consulta.txt", VotoConsulta::paraLinha, VotoConsulta::fromLinha);
    private final TableView<ConsultaPublica> tabela = new TableView<>();
    private final String nomeCidadao;
    private final DateTimeFormatter formato = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    public PainelVotacaoCidadao() {
        this.nomeCidadao = Sessao.getInstancia().getUtilizadorActual().getNome();

        Label titulo = new Label("Consultas Públicas e Referendos Locais");
        titulo.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");

        tabela.getColumns().setAll(List.of(
                coluna("Título", ConsultaPublica::getTitulo),
                coluna("Pergunta", ConsultaPublica::getPergunta),
                coluna("Bairro alvo", ConsultaPublica::getBairroAlvo),
                coluna("Prazo", ConsultaPublica::getPrazo),
                coluna("Meu voto", c -> votoDoCidadao(c.getId()))
        ));
        tabela.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        tabela.setPlaceholder(new Label("Sem consultas abertas no momento."));

        Button botaoSim = new Button("Votar Sim");
        botaoSim.setOnAction(e -> votar("SIM"));
        Button botaoNao = new Button("Votar Não");
        botaoNao.setOnAction(e -> votar("NÃO"));
        Button botaoActualizar = new Button("Actualizar");
        botaoActualizar.setOnAction(e -> carregar());

        VBox topo = new VBox(10, titulo);
        topo.setPadding(new Insets(15, 15, 0, 15));
        HBox botoes = new HBox(10, botaoSim, botaoNao, botaoActualizar);
        botoes.setPadding(new Insets(10));

        setTop(topo);
        setCenter(tabela);
        setBottom(botoes);
        BorderPane.setMargin(tabela, new Insets(10, 15, 0, 15));

        carregar();
    }

    private void carregar() {
        List<ConsultaPublica> abertas = repoConsultas.listarTodos().stream()
                .filter(c -> "Aberta".equalsIgnoreCase(c.getEstado()))
                .collect(Collectors.toList());
        tabela.setItems(FXCollections.observableArrayList(abertas));
    }

    private void votar(String voto) {
        ConsultaPublica consulta = tabela.getSelectionModel().getSelectedItem();
        if (consulta == null) {
            mostrarAviso("Seleccione uma consulta pública.");
            return;
        }
        if (!"-".equals(votoDoCidadao(consulta.getId()))) {
            mostrarAviso("Já registou voto nesta consulta.");
            return;
        }
        int id = repoVotos.proximoId(VotoConsulta::getId);
        repoVotos.adicionar(new VotoConsulta(id, consulta.getId(), nomeCidadao, voto, LocalDateTime.now().format(formato)));
        Auditoria.registar("VOTO_CONSULTA", nomeCidadao + " votou em consulta " + consulta.getId());
        carregar();
    }

    private String votoDoCidadao(int consultaId) {
        return repoVotos.listarTodos().stream()
                .filter(v -> v.getConsultaId() == consultaId && v.getCidadaoNome().equalsIgnoreCase(nomeCidadao))
                .map(VotoConsulta::getVoto)
                .findFirst()
                .orElse("-");
    }

    private void mostrarAviso(String mensagem) {
        Alert alerta = new Alert(Alert.AlertType.INFORMATION, mensagem, ButtonType.OK);
        alerta.setHeaderText(null);
        alerta.showAndWait();
    }

    private TableColumn<ConsultaPublica, String> coluna(String titulo, java.util.function.Function<ConsultaPublica, String> extrator) {
        TableColumn<ConsultaPublica, String> col = new TableColumn<>(titulo);
        col.setCellValueFactory(cell -> new javafx.beans.property.SimpleStringProperty(extrator.apply(cell.getValue())));
        return col;
    }
}
