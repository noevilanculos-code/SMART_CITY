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
import javafx.stage.Modality;
import javafx.stage.Stage;
import model.RequerimentoMunicipal;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

public class PainelMeusRequerimentos extends BorderPane {

    private final RepositorioFicheiro<RequerimentoMunicipal> repositorio =
            new RepositorioFicheiro<>("requerimentos.txt", RequerimentoMunicipal::paraLinha, RequerimentoMunicipal::fromLinha);
    private final TableView<RequerimentoMunicipal> tabela = new TableView<>();
    private final String nomeCidadao;

    public PainelMeusRequerimentos() {
        this.nomeCidadao = Sessao.getInstancia().getUtilizadorActual().getNome();

        Label titulo = new Label("Balcão Único — Meus Requerimentos");
        titulo.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");
        Label subtitulo = new Label("Pedidos administrativos gerais com triagem automática para o departamento correto.");
        subtitulo.setStyle("-fx-text-fill: #555;");

        tabela.getColumns().setAll(List.of(
                coluna("Ref.", r -> "REQ-" + String.format("%06d", r.getId())),
                coluna("Serviço", RequerimentoMunicipal::getServico),
                coluna("Estado", RequerimentoMunicipal::getEstado),
                coluna("Departamento", RequerimentoMunicipal::getDepartamento),
                coluna("Prioridade", RequerimentoMunicipal::getPrioridade),
                coluna("Pedido", RequerimentoMunicipal::getDataPedido),
                coluna("Prazo", RequerimentoMunicipal::getDataLimite),
                coluna("Responsável", r -> r.getResponsavel().isBlank() ? "-" : r.getResponsavel())
        ));
        tabela.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        tabela.setPlaceholder(new Label("Ainda não submeteu requerimentos gerais."));

        Button botaoNovo = new Button("Novo Requerimento");
        botaoNovo.setOnAction(e -> abrirFormulario());
        Button botaoActualizar = new Button("Actualizar");
        botaoActualizar.setOnAction(e -> carregar());

        VBox topo = new VBox(6, titulo, subtitulo);
        topo.setPadding(new Insets(15, 15, 0, 15));
        HBox rodape = new HBox(10, botaoNovo, botaoActualizar);
        rodape.setPadding(new Insets(10));

        setTop(topo);
        setCenter(tabela);
        setBottom(rodape);
        BorderPane.setMargin(tabela, new Insets(10, 15, 0, 15));

        carregar();
    }

    private void carregar() {
        tabela.setItems(FXCollections.observableArrayList(repositorio.listarTodos().stream()
                .filter(r -> r.getCidadaoNome().equalsIgnoreCase(nomeCidadao))
                .collect(Collectors.toList())));
    }

    private void abrirFormulario() {
        Stage janela = new Stage();
        janela.initModality(Modality.APPLICATION_MODAL);
        janela.setTitle("Novo Requerimento");

        ComboBox<String> comboServico = new ComboBox<>(FXCollections.observableArrayList(
                "Certidão municipal",
                "Declaração de residência",
                "Pedido de limpeza urbana",
                "Pedido de reparação de via",
                "Pedido de poda/árvore",
                "Autorização para evento",
                "Pedido de apoio social",
                "Reclamação administrativa",
                "Outro"
        ));
        comboServico.setValue("Certidão municipal");
        TextArea campoDescricao = new TextArea();
        campoDescricao.setPromptText("Explique o que precisa e inclua referências do local/processo.");
        campoDescricao.setPrefRowCount(4);
        TextField campoDocumentos = new TextField();
        campoDocumentos.setPromptText("Ex: BI, NUIT, comprovativo de residência, planta...");
        CheckBox checkUrgente = new CheckBox("Pedido urgente");

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.addRow(0, new Label("Serviço:"), comboServico);
        grid.addRow(1, new Label("Descrição:"), campoDescricao);
        grid.addRow(2, new Label("Documentos:"), campoDocumentos);
        grid.addRow(3, new Label("Prioridade:"), checkUrgente);

        Label resultado = new Label();
        resultado.setWrapText(true);

        Button botaoSubmeter = new Button("Submeter");
        botaoSubmeter.setOnAction(e -> {
            if (campoDescricao.getText().isBlank()) {
                resultado.setStyle("-fx-text-fill: #b00020;");
                resultado.setText("Preencha a descrição do requerimento.");
                return;
            }

            IATriagem.Sugestao sugestao = triagem(comboServico.getValue(), campoDescricao.getText(), checkUrgente.isSelected());
            int id = repositorio.proximoId(RequerimentoMunicipal::getId);
            RequerimentoMunicipal novo = new RequerimentoMunicipal(id, nomeCidadao, comboServico.getValue(),
                    campoDescricao.getText(), campoDocumentos.getText(), sugestao.departamento, sugestao.prioridade,
                    "Submetido", LocalDate.now().toString(),
                    LocalDate.now().plusDays("Alta".equals(sugestao.prioridade) ? 3 : 7).toString(),
                    "", "Triagem automática inicial.");
            repositorio.adicionar(novo);
            Auditoria.registar("REQUERIMENTO_CIDADAO", nomeCidadao + " submeteu " + comboServico.getValue());
            resultado.setStyle("-fx-text-fill: #2c6e49; -fx-font-weight: bold;");
            resultado.setText("Requerimento submetido: REQ-" + String.format("%06d", id)
                    + "\nDepartamento: " + sugestao.departamento + " — prioridade " + sugestao.prioridade + ".");
            carregar();
        });

        Button botaoFechar = new Button("Fechar");
        botaoFechar.setOnAction(e -> janela.close());

        VBox raiz = new VBox(15, grid, new HBox(10, botaoSubmeter, botaoFechar), resultado);
        raiz.setPadding(new Insets(20));
        janela.setScene(new Scene(raiz, 560, 380));
        janela.showAndWait();
    }

    private IATriagem.Sugestao triagem(String servico, String descricao, boolean urgente) {
        String texto = (servico + " " + descricao).toLowerCase();
        String departamento;
        if (texto.contains("certidão") || texto.contains("residência")) {
            departamento = "Atendimento Geral";
        } else if (texto.contains("limpeza") || texto.contains("lixo")) {
            departamento = "Recolha de Lixo";
        } else if (texto.contains("via") || texto.contains("estrada") || texto.contains("buraco")) {
            departamento = "Obras Públicas";
        } else if (texto.contains("árvore") || texto.contains("poda")) {
            departamento = "Espaços Verdes";
        } else if (texto.contains("evento")) {
            departamento = "Licenciamento";
        } else if (texto.contains("social")) {
            departamento = "Apoio Social";
        } else {
            departamento = IATriagem.sugerir(servico, descricao).departamento;
        }
        String prioridade = urgente ? "Alta" : IATriagem.sugerir(servico, descricao).prioridade;
        return new IATriagem.Sugestao(departamento, prioridade);
    }

    private TableColumn<RequerimentoMunicipal, String> coluna(String titulo, java.util.function.Function<RequerimentoMunicipal, String> extrator) {
        TableColumn<RequerimentoMunicipal, String> col = new TableColumn<>(titulo);
        col.setCellValueFactory(cell -> new javafx.beans.property.SimpleStringProperty(extrator.apply(cell.getValue())));
        return col;
    }
}
