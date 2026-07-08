package ui;

import core.Auditoria;
import core.IATriagem;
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
import javafx.stage.FileChooser;
import javafx.stage.Modality;
import javafx.stage.Stage;
import model.Reclamacao;

import java.io.File;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

/** Portal do cidadão: apenas vê e cria as SUAS reclamações — não edita nem remove registos municipais. */
public class PainelMinhasReclamacoes extends BorderPane {

    private final RepositorioFicheiro<Reclamacao> repositorio =
            new RepositorioFicheiro<>("reclamacoes.txt", Reclamacao::paraLinha, Reclamacao::fromLinha);
    private final TableView<Reclamacao> tabela = new TableView<>();
    private final String nomeCidadao;

    public PainelMinhasReclamacoes() {
        this.nomeCidadao = Sessao.getInstancia().getUtilizadorActual().getNome();

        Label titulo = new Label("Minhas Reclamações e Ocorrências");
        titulo.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");

        tabela.getColumns().setAll(List.of(
                coluna("Ref.", r -> "REC-" + String.format("%06d", r.getId())),
                coluna("Categoria", Reclamacao::getCategoria),
                coluna("Descrição", Reclamacao::getDescricao),
                coluna("Estado", Reclamacao::getEstado),
                coluna("Data", Reclamacao::getData),
                coluna("Prioridade", Reclamacao::getPrioridade),
                coluna("Bairro", r -> r.getBairro().isBlank() ? "-" : r.getBairro()),
                coluna("Distrito", r -> r.getDistrito().isBlank() ? "-" : r.getDistrito()),
                coluna("Responsável (IA sugeriu)", r -> r.getResponsavel().isBlank() ? "-" : r.getResponsavel()),
                coluna("Foto", r -> r.temFoto() ? "Sim" : "Não")
        ));
        tabela.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        tabela.setPlaceholder(new Label("Ainda não submeteu nenhuma reclamação."));

        Button botaoNova = new Button("Nova Reclamação");
        botaoNova.setOnAction(e -> abrirFormulario());
        Button botaoActualizar = new Button("Actualizar");
        botaoActualizar.setOnAction(e -> carregar());

        VBox topo = new VBox(10, titulo);
        topo.setPadding(new Insets(15, 15, 0, 15));
        HBox botoes = new HBox(10, botaoNova, botaoActualizar);
        botoes.setPadding(new Insets(10));

        setTop(topo);
        setCenter(tabela);
        setBottom(botoes);
        BorderPane.setMargin(tabela, new Insets(10, 15, 0, 15));

        carregar();
    }

    private void carregar() {
        List<Reclamacao> minhas = repositorio.listarTodos().stream()
                .filter(r -> r.getCidadaoNome().equalsIgnoreCase(nomeCidadao))
                .collect(Collectors.toList());
        tabela.setItems(FXCollections.observableArrayList(minhas));
    }

    private void abrirFormulario() {
        Stage janela = new Stage();
        janela.initModality(Modality.APPLICATION_MODAL);
        janela.setTitle("Nova Reclamação");

        TextField campoCategoria = new TextField();
        campoCategoria.setPromptText("Ex: Iluminação, Lixo, Estradas...");
        TextField campoDescricao = new TextField();
        campoDescricao.setPromptText("Descreva a situação (quanto mais detalhe, melhor a triagem da IA)");
        TextField campoBairro = new TextField();
        campoBairro.setPromptText("Bairro");
        TextField campoDistrito = new TextField();
        campoDistrito.setPromptText("Distrito");
        TextField campoCoordenadas = new TextField();
        campoCoordenadas.setPromptText("Coordenadas GPS ou referência");

        final String[] caminhoFoto = {""};
        Label rotuloFoto = new Label("(sem foto)");
        Button botaoFoto = new Button("Anexar Foto...");
        botaoFoto.setOnAction(e -> {
            FileChooser seletor = new FileChooser();
            seletor.setTitle("Escolher foto da ocorrência");
            seletor.getExtensionFilters().add(new FileChooser.ExtensionFilter("Imagens", "*.png", "*.jpg", "*.jpeg"));
            File ficheiro = seletor.showOpenDialog(janela);
            if (ficheiro != null) {
                caminhoFoto[0] = ficheiro.getAbsolutePath();
                rotuloFoto.setText(ficheiro.getName());
            }
        });

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.addRow(0, new Label("Categoria:"), campoCategoria);
        grid.addRow(1, new Label("Descrição:"), campoDescricao);
        grid.addRow(2, new Label("Bairro:"), campoBairro);
        grid.addRow(3, new Label("Distrito:"), campoDistrito);
        grid.addRow(4, new Label("Coordenadas:"), campoCoordenadas);
        grid.addRow(5, new Label("Foto:"), new HBox(8, rotuloFoto, botaoFoto));

        Label referenciaGerada = new Label();
        referenciaGerada.setStyle("-fx-text-fill: #2c6e49; -fx-font-weight: bold;");
        referenciaGerada.setWrapText(true);
        referenciaGerada.setMaxWidth(360);

        Button botaoSubmeter = new Button("Submeter");
        botaoSubmeter.setOnAction(e -> {
            if (campoCategoria.getText().isBlank() || campoDescricao.getText().isBlank()) {
                referenciaGerada.setStyle("-fx-text-fill: #b00020;");
                referenciaGerada.setText("Preencha a categoria e a descrição.");
                return;
            }
            IATriagem.Sugestao sugestao = IATriagem.sugerir(campoCategoria.getText(), campoDescricao.getText());

            int id = repositorio.proximoId(Reclamacao::getId);
            Reclamacao nova = new Reclamacao(id, nomeCidadao, campoCategoria.getText(), campoDescricao.getText(),
                    "Nova", LocalDate.now().toString(), normalizarPrioridade(sugestao.prioridade), sugestao.departamento, caminhoFoto[0],
                    campoBairro.getText(), campoDistrito.getText(), campoCoordenadas.getText());
            repositorio.adicionar(nova);
            Auditoria.registar("RECLAMACAO_CIDADAO", "Cidadão " + nomeCidadao + " submeteu: " + campoCategoria.getText());

            String referencia = "REC-" + String.format("%06d", id);
            referenciaGerada.setStyle("-fx-text-fill: #2c6e49; -fx-font-weight: bold;");
            referenciaGerada.setText("Reclamação submetida! Referência: " + referencia
                    + "\nIA de triagem (simulada) encaminhou para: " + sugestao.departamento
                    + " — prioridade sugerida: " + sugestao.prioridade);
            carregar();
        });

        Button botaoFechar = new Button("Fechar");
        botaoFechar.setOnAction(e -> janela.close());

        VBox raiz = new VBox(15, grid, new HBox(10, botaoSubmeter, botaoFechar), referenciaGerada);
        raiz.setPadding(new Insets(20));
        janela.setScene(new Scene(raiz));
        janela.showAndWait();
    }

    private String normalizarPrioridade(String prioridade) {
        if ("Alta".equalsIgnoreCase(prioridade)) return "Urgente";
        if ("Média".equalsIgnoreCase(prioridade)) return "Normal";
        return prioridade == null || prioridade.isBlank() ? "Normal" : prioridade;
    }

    private TableColumn<Reclamacao, String> coluna(String titulo, java.util.function.Function<Reclamacao, String> extrator) {
        TableColumn<Reclamacao, String> col = new TableColumn<>(titulo);
        col.setCellValueFactory(cell -> new javafx.beans.property.SimpleStringProperty(extrator.apply(cell.getValue())));
        return col;
    }
}
