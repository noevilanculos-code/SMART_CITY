package ui;

import core.Auditoria;
import core.Historico;
import core.Notificador;
import core.RepositorioFicheiro;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.Node;
import javafx.stage.Modality;
import javafx.stage.Stage;

public abstract class PainelCRUD<T> extends BorderPane {

    protected final RepositorioFicheiro<T> repositorio;
    protected final ObservableList<T> dados = FXCollections.observableArrayList();
    protected final TableView<T> tabela = new TableView<>();

    public PainelCRUD(RepositorioFicheiro<T> repositorio) {
        this.repositorio = repositorio;
        construirInterface();
        carregarDados();
    }

    protected abstract String getTitulo();
    protected abstract void configurarColunas(TableView<T> tabela);
    protected abstract GridPane construirFormulario(T existente);
    protected abstract T obterDoFormulario(T existente);

    // ---- Ganchos opcionais (por omissão desligados) para módulos que têm estado/timeline/dono ----

    /** Identificador único usado no histórico/comentários (ex: "RECLAMACAO"). Nulo = sem histórico. */
    protected String getTipoRegistoParaHistorico() { return null; }
    protected int getIdDoRegisto(T objeto) { return -1; }
    /** Estado actual do registo (ex: "Aberta"), usado para detectar mudanças e gerar histórico/notificação. */
    protected String extrairEstado(T objeto) { return null; }
    /** Nome do cidadão a notificar quando o estado muda. Nulo/"" = não notifica ninguém. */
    protected String extrairCidadaoAlvo(T objeto) { return null; }
    /** Painel extra de detalhes (histórico + comentários) para um registo seleccionado. Nulo = sem detalhes. */
    protected Node construirPainelDetalhes(T item) { return null; }

    private void construirInterface() {
        Label titulo = new Label(getTitulo());
        titulo.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");

        configurarColunas(tabela);
        tabela.setItems(dados);
        tabela.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        tabela.setPlaceholder(new Label("Sem registos. Utilize \"Adicionar\" para criar o primeiro."));

        Button btnNovo = new Button("Adicionar");
        Button btnEditar = new Button("Editar Seleccionado");
        Button btnRemover = new Button("Remover Seleccionado");
        Button btnActualizar = new Button("Actualizar Lista");
        Button btnDetalhes = new Button("Ver Detalhes / Histórico");

        btnNovo.setOnAction(e -> abrirFormulario(null));

        btnEditar.setOnAction(e -> {
            T seleccionado = tabela.getSelectionModel().getSelectedItem();
            if (seleccionado == null) {
                mostrarAviso("Seleccione um registo na tabela para editar.");
                return;
            }
            abrirFormulario(seleccionado);
        });

        btnRemover.setOnAction(e -> {
            T seleccionado = tabela.getSelectionModel().getSelectedItem();
            if (seleccionado == null) {
                mostrarAviso("Seleccione um registo na tabela para remover.");
                return;
            }
            Alert confirmacao = new Alert(Alert.AlertType.CONFIRMATION,
                    "Tem a certeza que deseja remover este registo?", ButtonType.YES, ButtonType.NO);
            confirmacao.setHeaderText(null);
            confirmacao.showAndWait().ifPresent(resposta -> {
                if (resposta == ButtonType.YES) {
                    repositorio.remover(seleccionado);
                    Auditoria.registar("REMOVER", getTitulo() + " -> " + seleccionado);
                    carregarDados();
                }
            });
        });

        btnActualizar.setOnAction(e -> carregarDados());

        btnDetalhes.setOnAction(e -> {
            T seleccionado = tabela.getSelectionModel().getSelectedItem();
            if (seleccionado == null) {
                mostrarAviso("Seleccione um registo na tabela para ver detalhes.");
                return;
            }
            Node painel = construirPainelDetalhes(seleccionado);
            if (painel == null) {
                mostrarAviso("Este módulo não tem histórico/comentários associados.");
                return;
            }
            Stage janela = new Stage();
            janela.initModality(Modality.APPLICATION_MODAL);
            janela.setTitle("Detalhes — " + getTitulo());
            janela.setScene(new Scene((javafx.scene.Parent) painel, 480, 520));
            janela.showAndWait();
        });

        HBox barraBotoes = new HBox(10, btnNovo, btnEditar, btnRemover, btnActualizar, btnDetalhes);
        barraBotoes.setPadding(new Insets(10));

        VBox topo = new VBox(10, titulo);
        topo.setPadding(new Insets(15, 15, 0, 15));

        setTop(topo);
        setCenter(tabela);
        setBottom(barraBotoes);
        BorderPane.setMargin(tabela, new Insets(10, 15, 0, 15));
    }

    protected void carregarDados() {
        dados.setAll(repositorio.listarTodos());
    }

    private void abrirFormulario(T existente) {
        Stage janela = new Stage();
        janela.initModality(Modality.APPLICATION_MODAL);
        janela.setTitle((existente == null ? "Novo registo — " : "Editar registo — ") + getTitulo());

        GridPane form = construirFormulario(existente);
        form.setHgap(10);
        form.setVgap(10);

        Button btnGuardar = new Button("Guardar");
        Button btnCancelar = new Button("Cancelar");
        btnCancelar.setOnAction(e -> janela.close());

        btnGuardar.setOnAction(e -> {
            try {
                T resultado = obterDoFormulario(existente);
                if (existente == null) {
                    repositorio.adicionar(resultado);
                    Auditoria.registar("ADICIONAR", getTitulo() + " -> " + resultado);
                } else {
                    repositorio.actualizar(existente, resultado);
                    Auditoria.registar("EDITAR", getTitulo() + " -> " + resultado);
                    processarMudancaDeEstado(existente, resultado);
                }
                carregarDados();
                janela.close();
            } catch (Exception ex) {
                mostrarAviso("Dados inválidos. Verifique os campos (números, datas, etc).\n" + ex.getMessage());
            }
        });

        HBox botoes = new HBox(10, btnGuardar, btnCancelar);
        VBox raiz = new VBox(15, form, botoes);
        raiz.setPadding(new Insets(20));
        janela.setScene(new Scene(raiz));
        janela.showAndWait();
    }

    /** Se o estado mudou, grava no histórico e notifica automaticamente o cidadão dono do registo. */
    private void processarMudancaDeEstado(T antigo, T novo) {
        String tipo = getTipoRegistoParaHistorico();
        if (tipo == null) return;

        String estadoAntigo = extrairEstado(antigo);
        String estadoNovo = extrairEstado(novo);
        if (estadoAntigo == null || estadoNovo == null || estadoAntigo.equals(estadoNovo)) return;

        int idRegisto = getIdDoRegisto(novo);
        Historico.registar(tipo, idRegisto, estadoAntigo, estadoNovo);

        String cidadao = extrairCidadaoAlvo(novo);
        if (cidadao != null && !cidadao.isBlank() && !cidadao.equalsIgnoreCase("Anónimo")) {
            Notificador.notificarCidadao(cidadao,
                    "O estado do seu pedido \"" + getTitulo() + "\" (ref. " + tipo + "-"
                            + String.format("%06d", idRegisto) + ") mudou de \"" + estadoAntigo + "\" para \"" + estadoNovo + "\".");
        }
    }

    protected void mostrarAviso(String mensagem) {
        Alert alerta = new Alert(Alert.AlertType.WARNING, mensagem, ButtonType.OK);
        alerta.setHeaderText(null);
        alerta.showAndWait();
    }

    protected TableColumn<T, String> coluna(String titulo, java.util.function.Function<T, String> extrator) {
        TableColumn<T, String> col = new TableColumn<>(titulo);
        col.setCellValueFactory(cell -> new javafx.beans.property.SimpleStringProperty(extrator.apply(cell.getValue())));
        return col;
    }
}
