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
import model.RegistoVulneravel;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class PainelMeuApoioSocial extends BorderPane {

    private final RepositorioFicheiro<RegistoVulneravel> repositorio =
            new RepositorioFicheiro<>("vulneraveis.txt", RegistoVulneravel::paraLinha, RegistoVulneravel::fromLinha);
    private final TableView<RegistoVulneravel> tabela = new TableView<>();
    private final String nomeCidadao;

    public PainelMeuApoioSocial() {
        this.nomeCidadao = Sessao.getInstancia().getUtilizadorActual().getNome();

        Label titulo = new Label("Apoio Social Ativo");
        titulo.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");
        Label subtitulo = new Label("Registe necessidades de acompanhamento para que o município possa gerar alertas de bem-estar.");
        subtitulo.setWrapText(true);
        subtitulo.setStyle("-fx-text-fill: #555;");

        tabela.getColumns().setAll(List.of(
                coluna("Morada", RegistoVulneravel::getMorada),
                coluna("Contacto de Emergência", RegistoVulneravel::getContactoEmergencia),
                coluna("Condição", RegistoVulneravel::getCondicao),
                coluna("Preferência", RegistoVulneravel::getPreferenciaAtendimento),
                coluna("Última interação", RegistoVulneravel::getUltimaInteracao),
                coluna("Consumo 24h", r -> r.isConsumoServicos24h() ? "Sim" : "Não"),
                coluna("Estado", RegistoVulneravel::getEstadoBemEstar)
        ));
        tabela.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        tabela.setPlaceholder(new Label("Ainda não existe registo de apoio social."));

        Button botaoEditar = new Button("Criar / Actualizar Registo");
        botaoEditar.setOnAction(e -> abrirFormulario());
        Button botaoInteracao = new Button("Registar Estou Bem");
        botaoInteracao.setOnAction(e -> registarInteracao());
        Button botaoActualizar = new Button("Actualizar");
        botaoActualizar.setOnAction(e -> carregar());

        VBox topo = new VBox(6, titulo, subtitulo);
        topo.setPadding(new Insets(15, 15, 0, 15));
        HBox botoes = new HBox(10, botaoEditar, botaoInteracao, botaoActualizar);
        botoes.setPadding(new Insets(10));

        setTop(topo);
        setCenter(tabela);
        setBottom(botoes);
        BorderPane.setMargin(tabela, new Insets(10, 15, 0, 15));

        carregar();
    }

    private Optional<RegistoVulneravel> meuRegisto() {
        return repositorio.listarTodos().stream()
                .filter(r -> r.getCidadaoNome().equalsIgnoreCase(nomeCidadao))
                .findFirst();
    }

    private void carregar() {
        List<RegistoVulneravel> meus = repositorio.listarTodos().stream()
                .filter(r -> r.getCidadaoNome().equalsIgnoreCase(nomeCidadao))
                .collect(Collectors.toList());
        tabela.setItems(FXCollections.observableArrayList(meus));
    }

    private void abrirFormulario() {
        RegistoVulneravel existente = meuRegisto().orElse(null);
        Stage janela = new Stage();
        janela.initModality(Modality.APPLICATION_MODAL);
        janela.setTitle("Registo de Apoio Social");

        TextField campoMorada = new TextField(existente != null ? existente.getMorada() : "");
        TextField campoContacto = new TextField(existente != null ? existente.getContactoEmergencia() : "");
        ComboBox<String> comboCondicao = new ComboBox<>(FXCollections.observableArrayList(
                "Idoso vive sozinho", "Pessoa com deficiência", "Doença crónica", "Cuidador principal ausente", "Outro"
        ));
        comboCondicao.setValue(existente != null ? existente.getCondicao() : "Idoso vive sozinho");
        TextField campoPreferencia = new TextField(existente != null ? existente.getPreferenciaAtendimento() : "");
        campoPreferencia.setPromptText("Ex: chamada telefónica, visita domiciliar, WhatsApp");
        CheckBox checkConsumo = new CheckBox("Houve consumo de água/luz nas últimas 24h");
        checkConsumo.setSelected(existente == null || existente.isConsumoServicos24h());
        TextArea campoObservacoes = new TextArea(existente != null ? existente.getObservacoes() : "");
        campoObservacoes.setPrefRowCount(3);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.addRow(0, new Label("Morada:"), campoMorada);
        grid.addRow(1, new Label("Contacto emergência:"), campoContacto);
        grid.addRow(2, new Label("Condição:"), comboCondicao);
        grid.addRow(3, new Label("Preferência:"), campoPreferencia);
        grid.addRow(4, new Label("Sinal 24h:"), checkConsumo);
        grid.addRow(5, new Label("Observações:"), campoObservacoes);

        Label resultado = new Label();

        Button botaoGuardar = new Button("Guardar");
        botaoGuardar.setOnAction(e -> {
            if (campoMorada.getText().isBlank() || campoContacto.getText().isBlank()) {
                resultado.setStyle("-fx-text-fill: #b00020;");
                resultado.setText("Preencha morada e contacto de emergência.");
                return;
            }
            int id = existente != null ? existente.getId() : repositorio.proximoId(RegistoVulneravel::getId);
            RegistoVulneravel novo = new RegistoVulneravel(id, nomeCidadao, campoMorada.getText(), campoContacto.getText(),
                    comboCondicao.getValue(), campoPreferencia.getText(), LocalDate.now().toString(),
                    checkConsumo.isSelected(), "Monitorizado", campoObservacoes.getText());
            if (existente == null) {
                repositorio.adicionar(novo);
            } else {
                repositorio.actualizar(existente, novo);
            }
            Auditoria.registar("APOIO_SOCIAL", "Registo vulnerável actualizado por " + nomeCidadao);
            resultado.setStyle("-fx-text-fill: #2c6e49; -fx-font-weight: bold;");
            resultado.setText("Registo guardado com sucesso.");
            carregar();
        });

        Button botaoFechar = new Button("Fechar");
        botaoFechar.setOnAction(e -> janela.close());

        VBox raiz = new VBox(15, grid, new HBox(10, botaoGuardar, botaoFechar), resultado);
        raiz.setPadding(new Insets(20));
        janela.setScene(new Scene(raiz, 560, 420));
        janela.showAndWait();
    }

    private void registarInteracao() {
        RegistoVulneravel existente = meuRegisto().orElse(null);
        if (existente == null) {
            Alert alerta = new Alert(Alert.AlertType.INFORMATION, "Crie primeiro o seu registo de apoio social.", ButtonType.OK);
            alerta.setHeaderText(null);
            alerta.showAndWait();
            return;
        }
        RegistoVulneravel actualizado = new RegistoVulneravel(existente.getId(), existente.getCidadaoNome(),
                existente.getMorada(), existente.getContactoEmergencia(), existente.getCondicao(),
                existente.getPreferenciaAtendimento(), LocalDate.now().toString(), true, "Monitorizado",
                existente.getObservacoes());
        repositorio.actualizar(existente, actualizado);
        Auditoria.registar("APOIO_SOCIAL_INTERACAO", nomeCidadao + " registou sinal de bem-estar.");
        carregar();
    }

    private TableColumn<RegistoVulneravel, String> coluna(String titulo, java.util.function.Function<RegistoVulneravel, String> extrator) {
        TableColumn<RegistoVulneravel, String> col = new TableColumn<>(titulo);
        col.setCellValueFactory(cell -> new javafx.beans.property.SimpleStringProperty(extrator.apply(cell.getValue())));
        return col;
    }
}
