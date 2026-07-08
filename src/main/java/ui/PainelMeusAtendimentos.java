package ui;

import core.Auditoria;
import core.RepositorioFicheiro;
import core.Sessao;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import model.AtendimentoVideo;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

public class PainelMeusAtendimentos extends BorderPane {

    private final RepositorioFicheiro<AtendimentoVideo> repositorio =
            new RepositorioFicheiro<>("atendimentos_video.txt", AtendimentoVideo::paraLinha, AtendimentoVideo::fromLinha);
    private final TableView<AtendimentoVideo> tabela = new TableView<>();
    private final String nomeCidadao;

    public PainelMeusAtendimentos() {
        this.nomeCidadao = Sessao.getInstancia().getUtilizadorActual().getNome();

        Label titulo = new Label("Balcão Único por Vídeo");
        titulo.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");

        tabela.getColumns().setAll(List.of(
                coluna("Ref.", a -> "VID-" + String.format("%06d", a.getId())),
                coluna("Assunto", AtendimentoVideo::getAssunto),
                coluna("Idioma", AtendimentoVideo::getIdioma),
                coluna("Língua Gestual", a -> a.isLinguaGestual() ? "Sim" : "Não"),
                coluna("Estado", AtendimentoVideo::getEstado),
                coluna("Agendado para", AtendimentoVideo::getDataAgendada),
                coluna("Link", a -> a.getLink().isBlank() ? "-" : a.getLink())
        ));
        tabela.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        tabela.setPlaceholder(new Label("Ainda não solicitou atendimento por vídeo."));

        Button botaoNovo = new Button("Solicitar Atendimento");
        botaoNovo.setOnAction(e -> abrirFormulario());
        Button botaoActualizar = new Button("Actualizar");
        botaoActualizar.setOnAction(e -> carregar());

        VBox topo = new VBox(10, titulo);
        topo.setPadding(new Insets(15, 15, 0, 15));
        HBox botoes = new HBox(10, botaoNovo, botaoActualizar);
        botoes.setPadding(new Insets(10));

        setTop(topo);
        setCenter(tabela);
        setBottom(botoes);
        BorderPane.setMargin(tabela, new Insets(10, 15, 0, 15));

        carregar();
    }

    private void carregar() {
        List<AtendimentoVideo> meus = repositorio.listarTodos().stream()
                .filter(a -> a.getCidadaoNome().equalsIgnoreCase(nomeCidadao))
                .collect(Collectors.toList());
        tabela.setItems(FXCollections.observableArrayList(meus));
    }

    private void abrirFormulario() {
        Stage janela = new Stage();
        janela.initModality(Modality.APPLICATION_MODAL);
        janela.setTitle("Solicitar Atendimento por Vídeo");

        TextArea campoAssunto = new TextArea();
        campoAssunto.setPromptText("Explique o assunto que pretende tratar com o município.");
        campoAssunto.setPrefRowCount(4);
        ComboBox<String> comboIdioma = new ComboBox<>(FXCollections.observableArrayList(
                "Português", "English", "Français", "Changana", "Sena", "Outro"
        ));
        comboIdioma.setValue("Português");
        CheckBox checkGestual = new CheckBox("Necessito de intérprete de Língua Gestual");

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.addRow(0, new Label("Assunto:"), campoAssunto);
        grid.addRow(1, new Label("Idioma:"), comboIdioma);
        grid.addRow(2, new Label("Acessibilidade:"), checkGestual);

        Label resultado = new Label();
        resultado.setWrapText(true);
        resultado.setMaxWidth(380);

        Button botaoSubmeter = new Button("Submeter Pedido");
        botaoSubmeter.setOnAction(e -> {
            if (campoAssunto.getText().isBlank()) {
                resultado.setStyle("-fx-text-fill: #b00020;");
                resultado.setText("Preencha o assunto do atendimento.");
                return;
            }
            int id = repositorio.proximoId(AtendimentoVideo::getId);
            AtendimentoVideo novo = new AtendimentoVideo(id, nomeCidadao, campoAssunto.getText(), comboIdioma.getValue(),
                    checkGestual.isSelected(), LocalDate.now().toString(), "-", "Solicitado", "", "");
            repositorio.adicionar(novo);
            Auditoria.registar("ATENDIMENTO_VIDEO", "Cidadão " + nomeCidadao + " solicitou atendimento por vídeo.");
            resultado.setStyle("-fx-text-fill: #2c6e49; -fx-font-weight: bold;");
            resultado.setText("Pedido registado! Referência: VID-" + String.format("%06d", id));
            carregar();
        });

        Button botaoFechar = new Button("Fechar");
        botaoFechar.setOnAction(e -> janela.close());

        VBox raiz = new VBox(15, grid, new HBox(10, botaoSubmeter, botaoFechar), resultado);
        raiz.setPadding(new Insets(20));
        janela.setScene(new Scene(raiz, 500, 320));
        janela.showAndWait();
    }

    private TableColumn<AtendimentoVideo, String> coluna(String titulo, java.util.function.Function<AtendimentoVideo, String> extrator) {
        TableColumn<AtendimentoVideo, String> col = new TableColumn<>(titulo);
        col.setCellValueFactory(cell -> new javafx.beans.property.SimpleStringProperty(extrator.apply(cell.getValue())));
        return col;
    }
}
