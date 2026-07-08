package ui;

import core.RepositorioFicheiro;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import model.AtendimentoVideo;
import model.Denuncia;
import model.OrdemTrabalho;
import model.PasseTransporte;
import model.Reclamacao;
import model.RequerimentoMunicipal;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class PainelProdutividade extends BorderPane {

    private final TableView<Metrica> tabela = new TableView<>();

    public PainelProdutividade() {
        Label titulo = new Label("Produtividade Operacional em Tempo Real");
        titulo.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");
        Label subtitulo = new Label("Resumo por departamento/responsável com base nos processos registados.");
        subtitulo.setStyle("-fx-text-fill: #555;");

        tabela.getColumns().setAll(List.of(
                coluna("Equipa / Responsável", Metrica::getResponsavel),
                coluna("Total", m -> String.valueOf(m.getTotal())),
                coluna("Concluídos", m -> String.valueOf(m.getConcluidos())),
                coluna("Pendentes", m -> String.valueOf(m.getPendentes())),
                coluna("Prioridade Alta", m -> String.valueOf(m.getAltas())),
                coluna("Taxa conclusão", Metrica::getTaxaConclusao)
        ));
        tabela.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        Button botaoActualizar = new Button("Actualizar Métricas");
        botaoActualizar.setOnAction(e -> carregar());

        VBox topo = new VBox(6, titulo, subtitulo);
        topo.setPadding(new Insets(15, 15, 0, 15));
        HBox rodape = new HBox(botaoActualizar);
        rodape.setPadding(new Insets(10));

        setTop(topo);
        setCenter(tabela);
        setBottom(rodape);
        BorderPane.setMargin(tabela, new Insets(10, 15, 0, 15));

        carregar();
    }

    private void carregar() {
        Map<String, Metrica> metricas = new LinkedHashMap<>();

        new RepositorioFicheiro<>("reclamacoes.txt", Reclamacao::paraLinha, Reclamacao::fromLinha).listarTodos()
                .forEach(r -> adicionar(metricas, valorOuPadrao(r.getResponsavel(), "Atendimento Geral"),
                        r.getEstado(), r.getPrioridade()));

        new RepositorioFicheiro<>("denuncias.txt", Denuncia::paraLinha, Denuncia::fromLinha).listarTodos()
                .forEach(d -> adicionar(metricas, valorOuPadrao(d.getDepartamento(), "Fiscalização"),
                        d.getEstado(), d.getPrioridade()));

        new RepositorioFicheiro<>("ordens_trabalho.txt", OrdemTrabalho::paraLinha, OrdemTrabalho::fromLinha).listarTodos()
                .forEach(o -> adicionar(metricas, valorOuPadrao(o.getResponsavel(),
                        valorOuPadrao(o.getDepartamento(), "Equipa de Campo")), o.getEstado(), o.getPrioridade()));

        new RepositorioFicheiro<>("requerimentos.txt", RequerimentoMunicipal::paraLinha, RequerimentoMunicipal::fromLinha).listarTodos()
                .forEach(r -> adicionar(metricas, valorOuPadrao(r.getResponsavel(),
                        valorOuPadrao(r.getDepartamento(), "Atendimento Geral")), r.getEstado(), r.getPrioridade()));

        new RepositorioFicheiro<>("atendimentos_video.txt", AtendimentoVideo::paraLinha, AtendimentoVideo::fromLinha).listarTodos()
                .forEach(a -> adicionar(metricas, "Balcão Vídeo / " + a.getIdioma(), a.getEstado(), "Média"));

        new RepositorioFicheiro<>("passes_transporte.txt", PasseTransporte::paraLinha, PasseTransporte::fromLinha).listarTodos()
                .forEach(p -> adicionar(metricas, "Transporte Urbano / Passes", p.getEstado(), "Média"));

        tabela.setItems(FXCollections.observableArrayList(metricas.values()));
    }

    private void adicionar(Map<String, Metrica> metricas, String responsavel, String estado, String prioridade) {
        Metrica metrica = metricas.computeIfAbsent(responsavel, Metrica::new);
        metrica.registar(estado, prioridade);
    }

    private String valorOuPadrao(String valor, String padrao) {
        return valor == null || valor.isBlank() ? padrao : valor;
    }

    private TableColumn<Metrica, String> coluna(String titulo, java.util.function.Function<Metrica, String> extrator) {
        TableColumn<Metrica, String> col = new TableColumn<>(titulo);
        col.setCellValueFactory(cell -> new javafx.beans.property.SimpleStringProperty(extrator.apply(cell.getValue())));
        return col;
    }

    public static class Metrica {
        private final String responsavel;
        private int total;
        private int concluidos;
        private int pendentes;
        private int altas;

        public Metrica(String responsavel) {
            this.responsavel = responsavel;
        }

        public void registar(String estado, String prioridade) {
            total++;
            String normalizado = estado == null ? "" : estado.toLowerCase();
            if (normalizado.contains("resol") || normalizado.contains("conclu") || normalizado.contains("atendido")
                    || normalizado.contains("aprov")) {
                concluidos++;
            } else {
                pendentes++;
            }
            if ("Alta".equalsIgnoreCase(prioridade)) {
                altas++;
            }
        }

        public String getResponsavel() { return responsavel; }
        public int getTotal() { return total; }
        public int getConcluidos() { return concluidos; }
        public int getPendentes() { return pendentes; }
        public int getAltas() { return altas; }
        public String getTaxaConclusao() {
            if (total == 0) return "0%";
            return Math.round((concluidos * 100.0) / total) + "%";
        }
    }
}
