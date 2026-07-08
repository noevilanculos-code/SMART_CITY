package ui;

import core.RepositorioFicheiro;
import core.Sessao;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import model.*;

import java.util.ArrayList;
import java.util.List;

public class PainelMeusCasos extends BorderPane {

    private final TableView<LinhaCaso> tabela = new TableView<>();
    private final String nomeCidadao;

    public PainelMeusCasos() {
        this.nomeCidadao = Sessao.getInstancia().getUtilizadorActual().getNome();

        Label titulo = new Label("Meus Casos — CRM do Cidadão");
        titulo.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");
        Label subtitulo = new Label("Linha de acompanhamento dos seus pedidos, denúncias e atendimentos.");
        subtitulo.setStyle("-fx-text-fill: #555;");

        tabela.getColumns().setAll(List.of(
                coluna("Referência", LinhaCaso::getReferencia),
                coluna("Tipo", LinhaCaso::getTipo),
                coluna("Resumo", LinhaCaso::getResumo),
                coluna("Estado", LinhaCaso::getEstado),
                coluna("Responsável", LinhaCaso::getResponsavel),
                coluna("Data", LinhaCaso::getData),
                coluna("Próximo passo", LinhaCaso::getProximoPasso)
        ));
        tabela.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        tabela.setPlaceholder(new Label("Ainda não há casos para acompanhar."));

        Button botaoActualizar = new Button("Actualizar Linha do Tempo");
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
        List<LinhaCaso> linhas = new ArrayList<>();

        new RepositorioFicheiro<>("reclamacoes.txt", Reclamacao::paraLinha, Reclamacao::fromLinha).listarTodos().stream()
                .filter(r -> r.getCidadaoNome().equalsIgnoreCase(nomeCidadao))
                .forEach(r -> linhas.add(new LinhaCaso("REC-" + fmt(r.getId()), "Reclamação",
                        r.getCategoria(), r.getEstado(), valorOuTraco(r.getResponsavel()), r.getData(),
                        proximoPasso(r.getEstado()))));

        new RepositorioFicheiro<>("licencas.txt", Licenca::paraLinha, Licenca::fromLinha).listarTodos().stream()
                .filter(l -> l.getRequerente().equalsIgnoreCase(nomeCidadao))
                .forEach(l -> linhas.add(new LinhaCaso("LIC-" + fmt(l.getId()), "Licença",
                        l.getTipo(), l.getEstado(), "Licenciamento", l.getDataPedido(), proximoPasso(l.getEstado()))));

        new RepositorioFicheiro<>("requerimentos.txt", RequerimentoMunicipal::paraLinha, RequerimentoMunicipal::fromLinha).listarTodos().stream()
                .filter(r -> r.getCidadaoNome().equalsIgnoreCase(nomeCidadao))
                .forEach(r -> linhas.add(new LinhaCaso("REQ-" + fmt(r.getId()), "Requerimento",
                        r.getServico(), r.getEstado(), valorOuTraco(r.getDepartamento()), r.getDataPedido(),
                        proximoPasso(r.getEstado()))));

        new RepositorioFicheiro<>("denuncias.txt", Denuncia::paraLinha, Denuncia::fromLinha).listarTodos().stream()
                .filter(d -> !d.isAnonima() && d.getCidadaoNome().equalsIgnoreCase(nomeCidadao))
                .forEach(d -> linhas.add(new LinhaCaso("DEN-" + fmt(d.getId()), "Denúncia",
                        d.getCategoria(), d.getEstado(), valorOuTraco(d.getDepartamento()), d.getData(),
                        proximoPasso(d.getEstado()))));

        new RepositorioFicheiro<>("passes_transporte.txt", PasseTransporte::paraLinha, PasseTransporte::fromLinha).listarTodos().stream()
                .filter(p -> p.getCidadaoNome().equalsIgnoreCase(nomeCidadao))
                .forEach(p -> linhas.add(new LinhaCaso("PAS-" + fmt(p.getId()), "Passe",
                        p.getTipoPasse(), p.getEstado(), "Transporte Urbano", p.getDataPedido(),
                        "Ativo".equalsIgnoreCase(p.getEstado()) ? "Válido até " + p.getValidadeFim() : proximoPasso(p.getEstado()))));

        new RepositorioFicheiro<>("atendimentos_video.txt", AtendimentoVideo::paraLinha, AtendimentoVideo::fromLinha).listarTodos().stream()
                .filter(a -> a.getCidadaoNome().equalsIgnoreCase(nomeCidadao))
                .forEach(a -> linhas.add(new LinhaCaso("VID-" + fmt(a.getId()), "Atendimento",
                        a.getAssunto(), a.getEstado(), a.getIdioma(), a.getDataPedido(),
                        a.getDataAgendada().equals("-") ? "Aguardar agendamento" : "Comparecer no horário agendado")));

        new RepositorioFicheiro<>("ordens_trabalho.txt", OrdemTrabalho::paraLinha, OrdemTrabalho::fromLinha).listarTodos().stream()
                .filter(o -> o.getCidadaoOrigem().equalsIgnoreCase(nomeCidadao))
                .forEach(o -> linhas.add(new LinhaCaso("OT-" + fmt(o.getId()), "Ordem de Trabalho",
                        o.getTarefa(), o.getEstado(), valorOuTraco(o.getResponsavel()), o.getDataCriacao(),
                        proximoPasso(o.getEstado()))));

        tabela.setItems(FXCollections.observableArrayList(linhas));
    }

    private String fmt(int id) {
        return String.format("%06d", id);
    }

    private String valorOuTraco(String valor) {
        return valor == null || valor.isBlank() ? "-" : valor;
    }

    private String proximoPasso(String estado) {
        if (estado == null) return "-";
        String normalizado = estado.toLowerCase();
        if (normalizado.contains("resol") || normalizado.contains("aprov") || normalizado.contains("conclu")) {
            return "Concluído; aguardar avaliação/notificação final";
        }
        if (normalizado.contains("rejeit")) {
            return "Consultar observações do município";
        }
        if (normalizado.contains("análise") || normalizado.contains("process")) {
            return "Em tratamento pelo departamento responsável";
        }
        return "Aguardar primeira decisão do município";
    }

    private TableColumn<LinhaCaso, String> coluna(String titulo, java.util.function.Function<LinhaCaso, String> extrator) {
        TableColumn<LinhaCaso, String> col = new TableColumn<>(titulo);
        col.setCellValueFactory(cell -> new javafx.beans.property.SimpleStringProperty(extrator.apply(cell.getValue())));
        return col;
    }

    public static class LinhaCaso {
        private final String referencia;
        private final String tipo;
        private final String resumo;
        private final String estado;
        private final String responsavel;
        private final String data;
        private final String proximoPasso;

        public LinhaCaso(String referencia, String tipo, String resumo, String estado, String responsavel, String data, String proximoPasso) {
            this.referencia = referencia;
            this.tipo = tipo;
            this.resumo = resumo;
            this.estado = estado;
            this.responsavel = responsavel;
            this.data = data;
            this.proximoPasso = proximoPasso;
        }

        public String getReferencia() { return referencia; }
        public String getTipo() { return tipo; }
        public String getResumo() { return resumo; }
        public String getEstado() { return estado; }
        public String getResponsavel() { return responsavel; }
        public String getData() { return data; }
        public String getProximoPasso() { return proximoPasso; }
    }
}
