package ui;

import core.RepositorioFicheiro;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TableCell;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import model.Reclamacao;

import java.io.File;
import java.time.LocalDate;

public class PainelReclamacoes extends PainelCRUD<Reclamacao> {

    // Departamentos disponíveis para atribuição (mesma lista usada pela IA de triagem simulada)
    private static final String[] DEPARTAMENTOS = {
            "Atendimento Geral", "Obras Públicas", "Recolha de Lixo", "Iluminação Pública",
            "Espaços Verdes", "Águas e Saneamento", "Transporte Urbano", "Fiscalização Ambiental",
            "Fiscalização Sanitária", "Polícia Municipal"
    };

    public PainelReclamacoes() {
        super(new RepositorioFicheiro<>("reclamacoes.txt", Reclamacao::paraLinha, Reclamacao::fromLinha));
    }

    @Override
    protected String getTitulo() { return "Reclamações e Ocorrências"; }

    @Override
    protected String getTipoRegistoParaHistorico() { return "RECLAMACAO"; }

    @Override
    protected int getIdDoRegisto(Reclamacao objeto) { return objeto.getId(); }

    @Override
    protected String extrairEstado(Reclamacao objeto) { return objeto.getEstado(); }

    @Override
    protected String extrairCidadaoAlvo(Reclamacao objeto) { return objeto.getCidadaoNome(); }

    @Override
    protected Node construirPainelDetalhes(Reclamacao item) {
        return PainelDetalhesRegisto.construir("RECLAMACAO", item.getId());
    }

    @Override
    protected void configurarColunas(TableView<Reclamacao> tabela) {
        TableColumn<Reclamacao, String> colunaPrioridade = coluna("Prioridade", Reclamacao::getPrioridade);
        colunaPrioridade.setCellFactory(c -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty ? null : item);
                setStyle(empty ? "" : estiloPrioridade(item));
            }
        });

        tabela.getColumns().setAll(java.util.List.of(
                coluna("ID", r -> String.valueOf(r.getId())),
                coluna("Cidadão", Reclamacao::getCidadaoNome),
                coluna("Categoria", Reclamacao::getCategoria),
                coluna("Descrição", Reclamacao::getDescricao),
                coluna("Estado", Reclamacao::getEstado),
                coluna("Data", Reclamacao::getData),
                colunaPrioridade,
                coluna("Responsável", r -> r.getResponsavel().isBlank() ? "(por atribuir)" : r.getResponsavel()),
                coluna("Bairro", r -> r.getBairro().isBlank() ? "-" : r.getBairro()),
                coluna("Distrito", r -> r.getDistrito().isBlank() ? "-" : r.getDistrito()),
                coluna("Coordenadas", r -> r.getCoordenadas().isBlank() ? "-" : r.getCoordenadas()),
                coluna("Foto", r -> r.temFoto() ? "Sim" : "Não")
        ));
    }

    private TextField campoCidadao, campoCategoria, campoDescricao, campoData, campoBairro, campoDistrito, campoCoordenadas;
    private ComboBox<String> comboEstado, comboPrioridade, comboResponsavel;
    private String caminhoFotoSeleccionada;
    private Label rotuloFoto;

    @Override
    protected GridPane construirFormulario(Reclamacao existente) {
        GridPane grid = new GridPane();
        campoCidadao = new TextField(existente != null ? existente.getCidadaoNome() : "");
        campoCategoria = new TextField(existente != null ? existente.getCategoria() : "");
        campoDescricao = new TextField(existente != null ? existente.getDescricao() : "");
        comboEstado = new ComboBox<>(FXCollections.observableArrayList("Nova", "Em análise", "Em execução", "Concluída", "Arquivada", "Resolvida"));
        comboEstado.setValue(existente != null ? existente.getEstado() : "Nova");
        campoData = new TextField(existente != null ? existente.getData() : LocalDate.now().toString());
        comboPrioridade = new ComboBox<>(FXCollections.observableArrayList("Baixa", "Normal", "Urgente", "Muito urgente", "Média", "Alta"));
        comboPrioridade.setValue(existente != null ? existente.getPrioridade() : "Média");
        campoBairro = new TextField(existente != null ? existente.getBairro() : "");
        campoDistrito = new TextField(existente != null ? existente.getDistrito() : "");
        campoCoordenadas = new TextField(existente != null ? existente.getCoordenadas() : "");
        campoCoordenadas.setPromptText("Ex: -19.84370, 34.83890");

        comboResponsavel = new ComboBox<>(FXCollections.observableArrayList(DEPARTAMENTOS));
        comboResponsavel.setEditable(true);
        comboResponsavel.setValue(existente != null && !existente.getResponsavel().isBlank() ? existente.getResponsavel() : "Atendimento Geral");

        caminhoFotoSeleccionada = existente != null ? existente.getFoto() : "";
        rotuloFoto = new Label(caminhoFotoSeleccionada.isBlank() ? "(sem foto)" : new File(caminhoFotoSeleccionada).getName());
        Button botaoEscolherFoto = new Button("Anexar Foto...");
        botaoEscolherFoto.setOnAction(e -> {
            FileChooser seletor = new FileChooser();
            seletor.setTitle("Escolher foto da ocorrência");
            seletor.getExtensionFilters().add(new FileChooser.ExtensionFilter("Imagens", "*.png", "*.jpg", "*.jpeg"));
            File ficheiro = seletor.showOpenDialog(botaoEscolherFoto.getScene() != null ? botaoEscolherFoto.getScene().getWindow() : null);
            if (ficheiro != null) {
                caminhoFotoSeleccionada = ficheiro.getAbsolutePath();
                rotuloFoto.setText(ficheiro.getName());
            }
        });
        Button botaoVerFoto = new Button("Ver Foto");
        botaoVerFoto.setOnAction(e -> mostrarFoto(caminhoFotoSeleccionada));

        grid.addRow(0, new Label("Nome do Cidadão:"), campoCidadao);
        grid.addRow(1, new Label("Categoria:"), campoCategoria);
        grid.addRow(2, new Label("Descrição:"), campoDescricao);
        grid.addRow(3, new Label("Estado:"), comboEstado);
        grid.addRow(4, new Label("Data (AAAA-MM-DD):"), campoData);
        grid.addRow(5, new Label("Prioridade:"), comboPrioridade);
        grid.addRow(6, new Label("Responsável/Departamento:"), comboResponsavel);
        grid.addRow(7, new Label("Bairro:"), campoBairro);
        grid.addRow(8, new Label("Distrito:"), campoDistrito);
        grid.addRow(9, new Label("Coordenadas:"), campoCoordenadas);
        grid.addRow(10, new Label("Foto:"), new HBox(8, rotuloFoto, botaoEscolherFoto, botaoVerFoto));
        return grid;
    }

    private void mostrarFoto(String caminho) {
        if (caminho == null || caminho.isBlank() || !new File(caminho).exists()) {
            Alert alerta = new Alert(Alert.AlertType.INFORMATION, "Não há nenhuma foto anexada a este registo.", ButtonType.OK);
            alerta.setHeaderText(null);
            alerta.showAndWait();
            return;
        }
        Stage janela = new Stage();
        janela.setTitle("Foto da Ocorrência");
        ImageView imagem = new ImageView(new Image(new File(caminho).toURI().toString()));
        imagem.setFitWidth(480);
        imagem.setPreserveRatio(true);
        janela.setScene(new javafx.scene.Scene(new javafx.scene.layout.StackPane(imagem)));
        janela.showAndWait();
    }

    @Override
    protected Reclamacao obterDoFormulario(Reclamacao existente) {
        int id = existente != null ? existente.getId() : repositorio.proximoId(Reclamacao::getId);
        return new Reclamacao(id, campoCidadao.getText(), campoCategoria.getText(), campoDescricao.getText(),
                comboEstado.getValue(), campoData.getText(), comboPrioridade.getValue(),
                comboResponsavel.getValue(), caminhoFotoSeleccionada,
                campoBairro.getText(), campoDistrito.getText(), campoCoordenadas.getText());
    }

    private String estiloPrioridade(String prioridade) {
        if (prioridade == null) return "";
        if (prioridade.equalsIgnoreCase("Muito urgente")) return "-fx-background-color: #7f1d1d; -fx-text-fill: white; -fx-font-weight: bold;";
        if (prioridade.equalsIgnoreCase("Urgente") || prioridade.equalsIgnoreCase("Alta")) return "-fx-background-color: #dc2626; -fx-text-fill: white; -fx-font-weight: bold;";
        if (prioridade.equalsIgnoreCase("Normal") || prioridade.equalsIgnoreCase("Média")) return "-fx-background-color: #facc15; -fx-text-fill: #111827;";
        return "-fx-background-color: #dcfce7; -fx-text-fill: #166534;";
    }
}
