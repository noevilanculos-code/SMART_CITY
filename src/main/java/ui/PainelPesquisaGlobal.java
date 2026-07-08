package ui;

import core.RepositorioFicheiro;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import model.*;

import java.util.ArrayList;
import java.util.List;

public class PainelPesquisaGlobal extends BorderPane {

    private final TextField campoPesquisa = new TextField();
    private final TableView<ResultadoPesquisa> tabela = new TableView<>();

    public PainelPesquisaGlobal() {
        Label titulo = new Label("Pesquisa Inteligente Global");
        titulo.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");
        campoPesquisa.setPromptText("Pesquisar cidadão, rua, bairro, licença, obra, reclamação, denúncia...");
        Button botaoPesquisar = new Button("Pesquisar");
        botaoPesquisar.setOnAction(e -> pesquisar());
        campoPesquisa.setOnAction(e -> pesquisar());

        tabela.getColumns().setAll(List.of(
                coluna("Tipo", ResultadoPesquisa::getTipo),
                coluna("Referência", ResultadoPesquisa::getReferencia),
                coluna("Título", ResultadoPesquisa::getTitulo),
                coluna("Estado", ResultadoPesquisa::getEstado),
                coluna("Localização/Cidadão", ResultadoPesquisa::getContexto)
        ));
        tabela.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        tabela.setPlaceholder(new Label("Digite algo para pesquisar em todo o município."));

        VBox topo = new VBox(8, titulo, new HBox(10, campoPesquisa, botaoPesquisar));
        topo.setPadding(new Insets(15, 15, 0, 15));
        setTop(topo);
        setCenter(tabela);
        BorderPane.setMargin(tabela, new Insets(10, 15, 15, 15));
    }

    private void pesquisar() {
        String termo = campoPesquisa.getText().trim().toLowerCase();
        if (termo.isBlank()) {
            tabela.setItems(FXCollections.observableArrayList());
            return;
        }
        List<ResultadoPesquisa> resultados = new ArrayList<>();

        new RepositorioFicheiro<>("cidadaos.txt", Cidadao::paraLinha, Cidadao::fromLinha).listarTodos()
                .forEach(c -> adicionarSe(resultados, termo, "Cidadão", "CID-" + fmt(c.getId()), c.getNome(), "Registado",
                        c.getBairro() + " | " + c.getTelefone(), c.getNome(), c.getNuit(), c.getBi(), c.getEmail(), c.getBairro()));

        new RepositorioFicheiro<>("reclamacoes.txt", Reclamacao::paraLinha, Reclamacao::fromLinha).listarTodos()
                .forEach(r -> adicionarSe(resultados, termo, "Reclamação", "REC-" + fmt(r.getId()), r.getCategoria(), r.getEstado(),
                        r.getCidadaoNome() + " | " + r.getBairro() + " | " + r.getCoordenadas(),
                        r.getCategoria(), r.getDescricao(), r.getCidadaoNome(), r.getBairro(), r.getDistrito(), r.getCoordenadas()));

        new RepositorioFicheiro<>("licencas.txt", Licenca::paraLinha, Licenca::fromLinha).listarTodos()
                .forEach(l -> adicionarSe(resultados, termo, "Licença", "LIC-" + fmt(l.getId()), l.getTipo(), l.getEstado(),
                        l.getRequerente(), l.getTipo(), l.getDescricao(), l.getRequerente(), l.getCodigoValidacao()));

        new RepositorioFicheiro<>("obras.txt", ObraPublica::paraLinha, ObraPublica::fromLinha).listarTodos()
                .forEach(o -> adicionarSe(resultados, termo, "Obra", "OBR-" + fmt(o.getId()), o.getNome(), o.getEstado(),
                        o.getLocalizacao(), o.getNome(), o.getLocalizacao(), o.getEstado()));

        new RepositorioFicheiro<>("denuncias.txt", Denuncia::paraLinha, Denuncia::fromLinha).listarTodos()
                .forEach(d -> adicionarSe(resultados, termo, "Denúncia", "DEN-" + fmt(d.getId()), d.getCategoria(), d.getEstado(),
                        d.getCidadaoVisivel() + " | " + d.getLocalizacao(), d.getCategoria(), d.getDescricao(),
                        d.getLocalizacao(), d.getDepartamento()));

        new RepositorioFicheiro<>("requerimentos.txt", RequerimentoMunicipal::paraLinha, RequerimentoMunicipal::fromLinha).listarTodos()
                .forEach(r -> adicionarSe(resultados, termo, "Requerimento", "REQ-" + fmt(r.getId()), r.getServico(), r.getEstado(),
                        r.getCidadaoNome() + " | " + r.getDepartamento(), r.getServico(), r.getDescricao(), r.getCidadaoNome(),
                        r.getDepartamento(), r.getResponsavel()));

        new RepositorioFicheiro<>("passes_transporte.txt", PasseTransporte::paraLinha, PasseTransporte::fromLinha).listarTodos()
                .forEach(p -> adicionarSe(resultados, termo, "Passe", "PAS-" + fmt(p.getId()), p.getTipoPasse(), p.getEstado(),
                        p.getCidadaoNome() + " | " + p.getZona(), p.getTipoPasse(), p.getCidadaoNome(), p.getZona()));

        tabela.setItems(FXCollections.observableArrayList(resultados));
    }

    private void adicionarSe(List<ResultadoPesquisa> resultados, String termo, String tipo, String referencia,
                             String titulo, String estado, String contexto, String... campos) {
        String texto = String.join(" ", campos).toLowerCase();
        if (texto.contains(termo)) {
            resultados.add(new ResultadoPesquisa(tipo, referencia, titulo, estado, contexto));
        }
    }

    private String fmt(int id) { return String.format("%06d", id); }

    private TableColumn<ResultadoPesquisa, String> coluna(String titulo, java.util.function.Function<ResultadoPesquisa, String> extrator) {
        TableColumn<ResultadoPesquisa, String> col = new TableColumn<>(titulo);
        col.setCellValueFactory(cell -> new javafx.beans.property.SimpleStringProperty(extrator.apply(cell.getValue())));
        return col;
    }

    public static class ResultadoPesquisa {
        private final String tipo;
        private final String referencia;
        private final String titulo;
        private final String estado;
        private final String contexto;

        public ResultadoPesquisa(String tipo, String referencia, String titulo, String estado, String contexto) {
            this.tipo = tipo;
            this.referencia = referencia;
            this.titulo = titulo;
            this.estado = estado;
            this.contexto = contexto;
        }

        public String getTipo() { return tipo; }
        public String getReferencia() { return referencia; }
        public String getTitulo() { return titulo; }
        public String getEstado() { return estado; }
        public String getContexto() { return contexto; }
    }
}
