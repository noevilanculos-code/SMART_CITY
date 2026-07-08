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
import model.Denuncia;

import java.io.File;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

public class PainelMinhasDenuncias extends BorderPane {

    private final RepositorioFicheiro<Denuncia> repositorio =
            new RepositorioFicheiro<>("denuncias.txt", Denuncia::paraLinha, Denuncia::fromLinha);
    private final TableView<Denuncia> tabela = new TableView<>();
    private final String nomeCidadao;

    public PainelMinhasDenuncias() {
        this.nomeCidadao = Sessao.getInstancia().getUtilizadorActual().getNome();

        Label titulo = new Label("Olho do Cidadão — Denúncias e Fiscalização Ativa");
        titulo.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");
        Label subtitulo = new Label("Registe ocorrências com categoria, localização e foto. Denúncias anónimas são encaminhadas sem aparecer nesta lista pessoal.");
        subtitulo.setWrapText(true);
        subtitulo.setStyle("-fx-text-fill: #555;");

        tabela.getColumns().setAll(List.of(
                coluna("Ref.", d -> "DEN-" + String.format("%06d", d.getId())),
                coluna("Categoria", Denuncia::getCategoria),
                coluna("Localização", Denuncia::getLocalizacao),
                coluna("Estado", Denuncia::getEstado),
                coluna("Prioridade", Denuncia::getPrioridade),
                coluna("Departamento", Denuncia::getDepartamento),
                coluna("Data", Denuncia::getData),
                coluna("Foto", d -> d.temFoto() ? "Sim" : "Não")
        ));
        tabela.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        tabela.setPlaceholder(new Label("Ainda não submeteu denúncias não anónimas."));

        Button botaoNova = new Button("Nova Denúncia");
        botaoNova.setOnAction(e -> abrirFormulario());
        Button botaoActualizar = new Button("Actualizar");
        botaoActualizar.setOnAction(e -> carregar());

        VBox topo = new VBox(6, titulo, subtitulo);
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
        List<Denuncia> minhas = repositorio.listarTodos().stream()
                .filter(d -> !d.isAnonima() && d.getCidadaoNome().equalsIgnoreCase(nomeCidadao))
                .collect(Collectors.toList());
        tabela.setItems(FXCollections.observableArrayList(minhas));
    }

    private void abrirFormulario() {
        Stage janela = new Stage();
        janela.initModality(Modality.APPLICATION_MODAL);
        janela.setTitle("Nova Denúncia");

        ComboBox<String> comboCategoria = new ComboBox<>(FXCollections.observableArrayList(
                "Estacionamento ilegal",
                "Despejo ilegal de entulho",
                "Poluição sonora",
                "Comércio sem licença",
                "Produto fora da validade",
                "Violência doméstica/abuso",
                "Maus-tratos a vulneráveis",
                "Iluminação/rua perigosa",
                "Outro"
        ));
        comboCategoria.setValue("Estacionamento ilegal");

        TextField campoLocalizacao = new TextField();
        campoLocalizacao.setPromptText("Ex: Bairro, rua, referência ou coordenadas GPS");
        TextArea campoDescricao = new TextArea();
        campoDescricao.setPromptText("Descreva o que aconteceu e por que exige fiscalização.");
        campoDescricao.setPrefRowCount(4);
        CheckBox checkAnonima = new CheckBox("Submeter como denúncia anónima");

        final String[] caminhoFoto = {""};
        Label rotuloFoto = new Label("(sem foto)");
        Button botaoFoto = new Button("Anexar Foto...");
        botaoFoto.setOnAction(e -> {
            FileChooser seletor = new FileChooser();
            seletor.setTitle("Escolher foto da denúncia");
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
        grid.addRow(0, new Label("Categoria:"), comboCategoria);
        grid.addRow(1, new Label("Localização:"), campoLocalizacao);
        grid.addRow(2, new Label("Descrição:"), campoDescricao);
        grid.addRow(3, new Label("Anonimato:"), checkAnonima);
        grid.addRow(4, new Label("Foto:"), new HBox(8, rotuloFoto, botaoFoto));

        Label resultado = new Label();
        resultado.setWrapText(true);
        resultado.setMaxWidth(430);

        Button botaoSubmeter = new Button("Submeter Denúncia");
        botaoSubmeter.setOnAction(e -> {
            if (campoLocalizacao.getText().isBlank() || campoDescricao.getText().isBlank()) {
                resultado.setStyle("-fx-text-fill: #b00020;");
                resultado.setText("Preencha a localização e a descrição.");
                return;
            }

            IATriagem.Sugestao sugestao = sugerirEncaminhamento(comboCategoria.getValue(), campoDescricao.getText());
            int id = repositorio.proximoId(Denuncia::getId);
            boolean anonima = checkAnonima.isSelected();
            Denuncia nova = new Denuncia(id, anonima ? "Anónimo" : nomeCidadao, comboCategoria.getValue(),
                    campoDescricao.getText(), campoLocalizacao.getText(), "Recebida", sugestao.prioridade,
                    sugestao.departamento, LocalDate.now().toString(), anonima, caminhoFoto[0]);
            repositorio.adicionar(nova);

            Auditoria.registar("DENUNCIA_CIDADAO",
                    (anonima ? "Denúncia anónima" : "Denúncia de " + nomeCidadao) + ": " + comboCategoria.getValue());
            resultado.setStyle("-fx-text-fill: #2c6e49; -fx-font-weight: bold;");
            resultado.setText("Denúncia submetida! Referência: DEN-" + String.format("%06d", id)
                    + "\nEncaminhamento automático: " + sugestao.departamento
                    + " — prioridade " + sugestao.prioridade + ".");
            carregar();
        });

        Button botaoFechar = new Button("Fechar");
        botaoFechar.setOnAction(e -> janela.close());

        VBox raiz = new VBox(15, grid, new HBox(10, botaoSubmeter, botaoFechar), resultado);
        raiz.setPadding(new Insets(20));
        janela.setScene(new Scene(raiz, 540, 390));
        janela.showAndWait();
    }

    private IATriagem.Sugestao sugerirEncaminhamento(String categoria, String descricao) {
        String texto = (categoria + " " + descricao).toLowerCase();
        if (texto.contains("violência") || texto.contains("abuso") || texto.contains("maus-tratos")) {
            return new IATriagem.Sugestao("Apoio Social / Polícia Municipal", "Alta");
        }
        if (texto.contains("licença") || texto.contains("comércio") || texto.contains("validade")) {
            return new IATriagem.Sugestao("Fiscalização Sanitária", "Alta");
        }
        return IATriagem.sugerir(categoria, descricao);
    }

    private TableColumn<Denuncia, String> coluna(String titulo, java.util.function.Function<Denuncia, String> extrator) {
        TableColumn<Denuncia, String> col = new TableColumn<>(titulo);
        col.setCellValueFactory(cell -> new javafx.beans.property.SimpleStringProperty(extrator.apply(cell.getValue())));
        return col;
    }
}
