package ui;

import core.Auditoria;
import core.Historico;
import core.Notificador;
import core.RepositorioFicheiro;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import model.Denuncia;
import model.OrdemTrabalho;

import java.io.File;
import java.time.LocalDate;

public class PainelDenunciasFiscalizacao extends PainelCRUD<Denuncia> {

    private static final String[] DEPARTAMENTOS = {
            "Fiscalização Ambiental", "Fiscalização Sanitária", "Polícia Municipal",
            "Apoio Social / Polícia Municipal", "Obras Públicas", "Iluminação Pública",
            "Recolha de Lixo", "Águas e Saneamento", "Atendimento Geral"
    };

    private final RepositorioFicheiro<OrdemTrabalho> repoOrdens =
            new RepositorioFicheiro<>("ordens_trabalho.txt", OrdemTrabalho::paraLinha, OrdemTrabalho::fromLinha);

    public PainelDenunciasFiscalizacao() {
        super(new RepositorioFicheiro<>("denuncias.txt", Denuncia::paraLinha, Denuncia::fromLinha));

        Button botaoCriarOT = new Button("Criar Ordem de Trabalho");
        botaoCriarOT.setOnAction(e -> criarOrdemDeTrabalho());
        Button botaoVerFoto = new Button("Ver Foto");
        botaoVerFoto.setOnAction(e -> {
            Denuncia seleccionada = tabela.getSelectionModel().getSelectedItem();
            if (seleccionada == null) {
                mostrarAviso("Seleccione uma denúncia.");
                return;
            }
            mostrarFoto(seleccionada.getFoto());
        });

        Node rodapeCrud = getBottom();
        VBox rodape = new VBox(8, rodapeCrud, new HBox(10, botaoCriarOT, botaoVerFoto));
        rodape.setPadding(new Insets(0, 10, 10, 10));
        setBottom(rodape);
    }

    @Override
    protected String getTitulo() { return "Portal de Denúncias e Fiscalização Ativa"; }

    @Override
    protected String getTipoRegistoParaHistorico() { return "DENUNCIA"; }

    @Override
    protected int getIdDoRegisto(Denuncia objeto) { return objeto.getId(); }

    @Override
    protected String extrairEstado(Denuncia objeto) { return objeto.getEstado(); }

    @Override
    protected String extrairCidadaoAlvo(Denuncia objeto) {
        return objeto.isAnonima() ? "" : objeto.getCidadaoNome();
    }

    @Override
    protected Node construirPainelDetalhes(Denuncia item) {
        return PainelDetalhesRegisto.construir("DENUNCIA", item.getId());
    }

    @Override
    protected void configurarColunas(TableView<Denuncia> tabela) {
        tabela.getColumns().setAll(java.util.List.of(
                coluna("ID", d -> String.valueOf(d.getId())),
                coluna("Cidadão", Denuncia::getCidadaoVisivel),
                coluna("Categoria", Denuncia::getCategoria),
                coluna("Localização", Denuncia::getLocalizacao),
                coluna("Estado", Denuncia::getEstado),
                coluna("Prioridade", Denuncia::getPrioridade),
                coluna("Departamento", Denuncia::getDepartamento),
                coluna("Data", Denuncia::getData),
                coluna("Foto", d -> d.temFoto() ? "Sim" : "Não")
        ));
    }

    private TextField campoCidadao, campoLocalizacao, campoData, campoFoto;
    private TextArea campoDescricao;
    private ComboBox<String> comboCategoria, comboEstado, comboPrioridade, comboDepartamento;
    private CheckBox checkAnonima;

    @Override
    protected GridPane construirFormulario(Denuncia existente) {
        GridPane grid = new GridPane();

        campoCidadao = new TextField(existente != null ? existente.getCidadaoNome() : "");
        comboCategoria = new ComboBox<>(FXCollections.observableArrayList(
                "Estacionamento ilegal", "Despejo ilegal de entulho", "Poluição sonora",
                "Comércio sem licença", "Produto fora da validade", "Violência doméstica/abuso",
                "Maus-tratos a vulneráveis", "Iluminação/rua perigosa", "Outro"
        ));
        comboCategoria.setValue(existente != null ? existente.getCategoria() : "Estacionamento ilegal");
        campoDescricao = new TextArea(existente != null ? existente.getDescricao() : "");
        campoDescricao.setPrefRowCount(3);
        campoLocalizacao = new TextField(existente != null ? existente.getLocalizacao() : "");
        comboEstado = new ComboBox<>(FXCollections.observableArrayList("Recebida", "Em análise", "Encaminhada", "Resolvida", "Arquivada"));
        comboEstado.setValue(existente != null ? existente.getEstado() : "Recebida");
        comboPrioridade = new ComboBox<>(FXCollections.observableArrayList("Baixa", "Média", "Alta"));
        comboPrioridade.setValue(existente != null ? existente.getPrioridade() : "Média");
        comboDepartamento = new ComboBox<>(FXCollections.observableArrayList(DEPARTAMENTOS));
        comboDepartamento.setEditable(true);
        comboDepartamento.setValue(existente != null ? existente.getDepartamento() : "Fiscalização Ambiental");
        campoData = new TextField(existente != null ? existente.getData() : LocalDate.now().toString());
        checkAnonima = new CheckBox("Denúncia anónima");
        checkAnonima.setSelected(existente != null && existente.isAnonima());
        campoFoto = new TextField(existente != null ? existente.getFoto() : "");
        Button botaoFoto = new Button("Escolher...");
        botaoFoto.setOnAction(e -> escolherFoto(campoFoto));

        grid.addRow(0, new Label("Cidadão:"), campoCidadao);
        grid.addRow(1, new Label("Categoria:"), comboCategoria);
        grid.addRow(2, new Label("Descrição:"), campoDescricao);
        grid.addRow(3, new Label("Localização:"), campoLocalizacao);
        grid.addRow(4, new Label("Estado:"), comboEstado);
        grid.addRow(5, new Label("Prioridade:"), comboPrioridade);
        grid.addRow(6, new Label("Departamento:"), comboDepartamento);
        grid.addRow(7, new Label("Data:"), campoData);
        grid.addRow(8, new Label("Anonimato:"), checkAnonima);
        grid.addRow(9, new Label("Foto:"), new HBox(8, campoFoto, botaoFoto));
        return grid;
    }

    @Override
    protected Denuncia obterDoFormulario(Denuncia existente) {
        int id = existente != null ? existente.getId() : repositorio.proximoId(Denuncia::getId);
        boolean anonima = checkAnonima.isSelected();
        return new Denuncia(id, anonima ? "Anónimo" : campoCidadao.getText(), comboCategoria.getValue(),
                campoDescricao.getText(), campoLocalizacao.getText(), comboEstado.getValue(),
                comboPrioridade.getValue(), comboDepartamento.getValue(), campoData.getText(), anonima,
                campoFoto.getText());
    }

    private void criarOrdemDeTrabalho() {
        Denuncia denuncia = tabela.getSelectionModel().getSelectedItem();
        if (denuncia == null) {
            mostrarAviso("Seleccione uma denúncia para gerar a ordem de trabalho.");
            return;
        }
        boolean jaExiste = repoOrdens.listarTodos().stream()
                .anyMatch(o -> "DENUNCIA".equals(o.getOrigemTipo()) && o.getOrigemId() == denuncia.getId());
        if (jaExiste) {
            mostrarAviso("Já existe uma ordem de trabalho criada para esta denúncia.");
            return;
        }

        int id = repoOrdens.proximoId(OrdemTrabalho::getId);
        OrdemTrabalho ordem = new OrdemTrabalho(id, "DENUNCIA", denuncia.getId(),
                denuncia.isAnonima() ? "" : denuncia.getCidadaoNome(), denuncia.getDepartamento(), "",
                denuncia.getLocalizacao(), "Fiscalizar/Resolver: " + denuncia.getCategoria() + " — " + denuncia.getDescricao(),
                "Planeada", denuncia.getPrioridade(), LocalDate.now().toString(),
                "Kit de fiscalização; telemóvel para evidências; viatura se necessário",
                denuncia.getFoto(), "");
        repoOrdens.adicionar(ordem);

        Denuncia actualizada = new Denuncia(denuncia.getId(), denuncia.getCidadaoNome(), denuncia.getCategoria(),
                denuncia.getDescricao(), denuncia.getLocalizacao(), "Encaminhada", denuncia.getPrioridade(),
                denuncia.getDepartamento(), denuncia.getData(), denuncia.isAnonima(), denuncia.getFoto());
        repositorio.actualizar(denuncia, actualizada);
        Historico.registar("DENUNCIA", denuncia.getId(), denuncia.getEstado(), "Encaminhada");
        if (!denuncia.isAnonima()) {
            Notificador.notificarCidadao(denuncia.getCidadaoNome(),
                    "A sua denúncia DEN-" + String.format("%06d", denuncia.getId())
                            + " foi encaminhada para uma ordem de trabalho municipal.");
        }
        Auditoria.registar("ORDEM_TRABALHO_AUTO", "Criada OT-" + String.format("%06d", id)
                + " a partir da denúncia DEN-" + String.format("%06d", denuncia.getId()));
        carregarDados();
        mostrarAviso("Ordem de trabalho criada: OT-" + String.format("%06d", id));
    }

    private void escolherFoto(TextField destino) {
        FileChooser seletor = new FileChooser();
        seletor.setTitle("Escolher foto");
        seletor.getExtensionFilters().add(new FileChooser.ExtensionFilter("Imagens", "*.png", "*.jpg", "*.jpeg"));
        File ficheiro = seletor.showOpenDialog(getScene() != null ? getScene().getWindow() : null);
        if (ficheiro != null) {
            destino.setText(ficheiro.getAbsolutePath());
        }
    }

    private void mostrarFoto(String caminho) {
        if (caminho == null || caminho.isBlank() || !new File(caminho).exists()) {
            mostrarAviso("Não há foto disponível para este registo.");
            return;
        }
        Stage janela = new Stage();
        janela.setTitle("Foto da Denúncia");
        ImageView imagem = new ImageView(new Image(new File(caminho).toURI().toString()));
        imagem.setFitWidth(520);
        imagem.setPreserveRatio(true);
        janela.setScene(new javafx.scene.Scene(new javafx.scene.layout.StackPane(imagem)));
        janela.showAndWait();
    }
}
