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
import model.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class PainelAvaliarServicos extends BorderPane {

    private final RepositorioFicheiro<AvaliacaoServico> repoAvaliacoes =
            new RepositorioFicheiro<>("avaliacoes_servico.txt", AvaliacaoServico::paraLinha, AvaliacaoServico::fromLinha);
    private final TableView<ItemAvaliavel> tabela = new TableView<>();
    private final String nomeCidadao;

    public PainelAvaliarServicos() {
        this.nomeCidadao = Sessao.getInstancia().getUtilizadorActual().getNome();

        Label titulo = new Label("Avaliar Serviços Municipais");
        titulo.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");
        Label subtitulo = new Label("Avalie processos concluídos para alimentar a produtividade e satisfação da cidade.");
        subtitulo.setStyle("-fx-text-fill: #555;");

        tabela.getColumns().setAll(List.of(
                coluna("Referência", ItemAvaliavel::getReferencia),
                coluna("Tipo", ItemAvaliavel::getTipo),
                coluna("Serviço", ItemAvaliavel::getServico),
                coluna("Estado", ItemAvaliavel::getEstado),
                coluna("Data", ItemAvaliavel::getData)
        ));
        tabela.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        tabela.setPlaceholder(new Label("Sem serviços concluídos por avaliar."));

        Button botaoAvaliar = new Button("Avaliar Seleccionado");
        botaoAvaliar.setOnAction(e -> abrirAvaliacao());
        Button botaoActualizar = new Button("Actualizar");
        botaoActualizar.setOnAction(e -> carregar());

        VBox topo = new VBox(6, titulo, subtitulo);
        topo.setPadding(new Insets(15, 15, 0, 15));
        HBox rodape = new HBox(10, botaoAvaliar, botaoActualizar);
        rodape.setPadding(new Insets(10));

        setTop(topo);
        setCenter(tabela);
        setBottom(rodape);
        BorderPane.setMargin(tabela, new Insets(10, 15, 0, 15));

        carregar();
    }

    private void carregar() {
        List<ItemAvaliavel> itens = new ArrayList<>();

        new RepositorioFicheiro<>("reclamacoes.txt", Reclamacao::paraLinha, Reclamacao::fromLinha).listarTodos().stream()
                .filter(r -> r.getCidadaoNome().equalsIgnoreCase(nomeCidadao) && concluido(r.getEstado()))
                .forEach(r -> itens.add(new ItemAvaliavel("RECLAMACAO", r.getId(), "REC-" + fmt(r.getId()),
                        "Reclamação", r.getCategoria(), r.getEstado(), r.getData())));

        new RepositorioFicheiro<>("denuncias.txt", Denuncia::paraLinha, Denuncia::fromLinha).listarTodos().stream()
                .filter(d -> !d.isAnonima() && d.getCidadaoNome().equalsIgnoreCase(nomeCidadao) && concluido(d.getEstado()))
                .forEach(d -> itens.add(new ItemAvaliavel("DENUNCIA", d.getId(), "DEN-" + fmt(d.getId()),
                        "Denúncia", d.getCategoria(), d.getEstado(), d.getData())));

        new RepositorioFicheiro<>("licencas.txt", Licenca::paraLinha, Licenca::fromLinha).listarTodos().stream()
                .filter(l -> l.getRequerente().equalsIgnoreCase(nomeCidadao) && concluido(l.getEstado()))
                .forEach(l -> itens.add(new ItemAvaliavel("LICENCA", l.getId(), "LIC-" + fmt(l.getId()),
                        "Licença", l.getTipo(), l.getEstado(), l.getDataPedido())));

        new RepositorioFicheiro<>("requerimentos.txt", RequerimentoMunicipal::paraLinha, RequerimentoMunicipal::fromLinha).listarTodos().stream()
                .filter(r -> r.getCidadaoNome().equalsIgnoreCase(nomeCidadao) && concluido(r.getEstado()))
                .forEach(r -> itens.add(new ItemAvaliavel("REQUERIMENTO", r.getId(), "REQ-" + fmt(r.getId()),
                        "Requerimento", r.getServico(), r.getEstado(), r.getDataPedido())));

        new RepositorioFicheiro<>("passes_transporte.txt", PasseTransporte::paraLinha, PasseTransporte::fromLinha).listarTodos().stream()
                .filter(p -> p.getCidadaoNome().equalsIgnoreCase(nomeCidadao) && concluido(p.getEstado()))
                .forEach(p -> itens.add(new ItemAvaliavel("PASSE", p.getId(), "PAS-" + fmt(p.getId()),
                        "Passe", p.getTipoPasse(), p.getEstado(), p.getDataPedido())));

        List<ItemAvaliavel> naoAvaliados = itens.stream()
                .filter(i -> !jaAvaliado(i.getTipoRegisto(), i.getIdRegisto()))
                .collect(Collectors.toList());
        tabela.setItems(FXCollections.observableArrayList(naoAvaliados));
    }

    private void abrirAvaliacao() {
        ItemAvaliavel item = tabela.getSelectionModel().getSelectedItem();
        if (item == null) {
            mostrarAviso("Seleccione um serviço concluído.");
            return;
        }

        Stage janela = new Stage();
        janela.initModality(Modality.APPLICATION_MODAL);
        janela.setTitle("Avaliar Serviço");

        ComboBox<Integer> comboNota = new ComboBox<>(FXCollections.observableArrayList(1, 2, 3, 4, 5));
        comboNota.setValue(5);
        TextArea campoComentario = new TextArea();
        campoComentario.setPromptText("Comentário opcional");
        campoComentario.setPrefRowCount(3);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.addRow(0, new Label("Serviço:"), new Label(item.getReferencia() + " — " + item.getServico()));
        grid.addRow(1, new Label("Classificação:"), comboNota);
        grid.addRow(2, new Label("Comentário:"), campoComentario);

        Button botaoGuardar = new Button("Guardar Avaliação");
        botaoGuardar.setOnAction(e -> {
            int id = repoAvaliacoes.proximoId(AvaliacaoServico::getId);
            repoAvaliacoes.adicionar(new AvaliacaoServico(id, nomeCidadao, item.getTipoRegisto(), item.getIdRegisto(),
                    item.getServico(), comboNota.getValue(), campoComentario.getText(), LocalDate.now().toString()));
            Auditoria.registar("AVALIACAO_SERVICO", nomeCidadao + " avaliou " + item.getReferencia());
            carregar();
            janela.close();
        });

        Button botaoCancelar = new Button("Cancelar");
        botaoCancelar.setOnAction(e -> janela.close());

        VBox raiz = new VBox(15, grid, new HBox(10, botaoGuardar, botaoCancelar));
        raiz.setPadding(new Insets(20));
        janela.setScene(new Scene(raiz, 520, 260));
        janela.showAndWait();
    }

    private boolean concluido(String estado) {
        if (estado == null) return false;
        String e = estado.toLowerCase();
        return e.contains("resol") || e.contains("aprov") || e.contains("conclu")
                || e.contains("atendido") || e.contains("ativo");
    }

    private boolean jaAvaliado(String tipo, int id) {
        return repoAvaliacoes.listarTodos().stream()
                .anyMatch(a -> a.getCidadaoNome().equalsIgnoreCase(nomeCidadao)
                        && a.getTipoRegisto().equalsIgnoreCase(tipo)
                        && a.getIdRegisto() == id);
    }

    private String fmt(int id) {
        return String.format("%06d", id);
    }

    private void mostrarAviso(String mensagem) {
        Alert alerta = new Alert(Alert.AlertType.INFORMATION, mensagem, ButtonType.OK);
        alerta.setHeaderText(null);
        alerta.showAndWait();
    }

    private TableColumn<ItemAvaliavel, String> coluna(String titulo, java.util.function.Function<ItemAvaliavel, String> extrator) {
        TableColumn<ItemAvaliavel, String> col = new TableColumn<>(titulo);
        col.setCellValueFactory(cell -> new javafx.beans.property.SimpleStringProperty(extrator.apply(cell.getValue())));
        return col;
    }

    public static class ItemAvaliavel {
        private final String tipoRegisto;
        private final int idRegisto;
        private final String referencia;
        private final String tipo;
        private final String servico;
        private final String estado;
        private final String data;

        public ItemAvaliavel(String tipoRegisto, int idRegisto, String referencia, String tipo,
                             String servico, String estado, String data) {
            this.tipoRegisto = tipoRegisto;
            this.idRegisto = idRegisto;
            this.referencia = referencia;
            this.tipo = tipo;
            this.servico = servico;
            this.estado = estado;
            this.data = data;
        }

        public String getTipoRegisto() { return tipoRegisto; }
        public int getIdRegisto() { return idRegisto; }
        public String getReferencia() { return referencia; }
        public String getTipo() { return tipo; }
        public String getServico() { return servico; }
        public String getEstado() { return estado; }
        public String getData() { return data; }
    }
}
