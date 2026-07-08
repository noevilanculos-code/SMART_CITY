package ui;

import core.RepositorioFicheiro;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import model.*;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class PainelCentroComandoExecutivo extends BorderPane {

    private final FlowPane cartoes = new FlowPane(12, 12);
    private final TableView<IndicadorDepartamento> tabelaDepartamentos = new TableView<>();

    public PainelCentroComandoExecutivo() {
        Label titulo = new Label("Centro de Comando Executivo");
        titulo.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");
        Label subtitulo = new Label("Visão integrada para admin: procura, execução, receita, risco e satisfação.");
        subtitulo.setStyle("-fx-text-fill: #555;");

        tabelaDepartamentos.getColumns().setAll(List.of(
                coluna("Departamento", IndicadorDepartamento::getDepartamento),
                coluna("Pendentes", i -> String.valueOf(i.getPendentes())),
                coluna("Concluídos", i -> String.valueOf(i.getConcluidos())),
                coluna("Prioridade Alta", i -> String.valueOf(i.getAltas())),
                coluna("Taxa conclusão", IndicadorDepartamento::getTaxaConclusao)
        ));
        tabelaDepartamentos.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        tabelaDepartamentos.setPlaceholder(new Label("Sem dados departamentais."));

        Button botaoActualizar = new Button("Actualizar Centro de Comando");
        botaoActualizar.setOnAction(e -> carregar());

        VBox topo = new VBox(6, titulo, subtitulo, cartoes);
        topo.setPadding(new Insets(15));
        HBox rodape = new HBox(botaoActualizar);
        rodape.setPadding(new Insets(10));

        setTop(topo);
        setCenter(tabelaDepartamentos);
        setBottom(rodape);
        BorderPane.setMargin(tabelaDepartamentos, new Insets(0, 15, 0, 15));

        carregar();
    }

    private void carregar() {
        cartoes.getChildren().clear();

        List<Cidadao> cidadaos = new RepositorioFicheiro<>("cidadaos.txt", Cidadao::paraLinha, Cidadao::fromLinha).listarTodos();
        List<Reclamacao> reclamacoes = new RepositorioFicheiro<>("reclamacoes.txt", Reclamacao::paraLinha, Reclamacao::fromLinha).listarTodos();
        List<Denuncia> denuncias = new RepositorioFicheiro<>("denuncias.txt", Denuncia::paraLinha, Denuncia::fromLinha).listarTodos();
        List<Licenca> licencas = new RepositorioFicheiro<>("licencas.txt", Licenca::paraLinha, Licenca::fromLinha).listarTodos();
        List<RequerimentoMunicipal> requerimentos = new RepositorioFicheiro<>("requerimentos.txt", RequerimentoMunicipal::paraLinha, RequerimentoMunicipal::fromLinha).listarTodos();
        List<OrdemTrabalho> ordens = new RepositorioFicheiro<>("ordens_trabalho.txt", OrdemTrabalho::paraLinha, OrdemTrabalho::fromLinha).listarTodos();
        List<Taxa> taxas = new RepositorioFicheiro<>("taxas.txt", Taxa::paraLinha, Taxa::fromLinha).listarTodos();
        List<PasseTransporte> passes = new RepositorioFicheiro<>("passes_transporte.txt", PasseTransporte::paraLinha, PasseTransporte::fromLinha).listarTodos();
        List<RegistoVulneravel> vulneraveis = new RepositorioFicheiro<>("vulneraveis.txt", RegistoVulneravel::paraLinha, RegistoVulneravel::fromLinha).listarTodos();
        List<AvaliacaoServico> avaliacoes = new RepositorioFicheiro<>("avaliacoes_servico.txt", AvaliacaoServico::paraLinha, AvaliacaoServico::fromLinha).listarTodos();

        int backlog = contarPendentes(reclamacoes, denuncias, licencas, requerimentos, ordens, taxas, passes, vulneraveis);
        int vencidos = (int) requerimentos.stream().filter(r -> pendente(r.getEstado()) && vencido(r.getDataLimite())).count();
        int alertasSociais = (int) vulneraveis.stream().filter(v -> "Alerta gerado".equalsIgnoreCase(v.getEstadoBemEstar())).count();
        double receita = taxas.stream().filter(t -> t.getEstado().toLowerCase().contains("aprov") || t.getEstado().equalsIgnoreCase("Paga"))
                .mapToDouble(Taxa::getValor).sum()
                + passes.stream().filter(p -> "Ativo".equalsIgnoreCase(p.getEstado())).mapToDouble(PasseTransporte::getValor).sum();
        double satisfacao = avaliacoes.isEmpty() ? 0 : avaliacoes.stream().mapToInt(AvaliacaoServico::getClassificacao).average().orElse(0);

        cartoes.getChildren().addAll(
                cartao("Cidadãos", String.valueOf(cidadaos.size())),
                cartao("Backlog Operacional", String.valueOf(backlog)),
                cartao("SLA Vencido", String.valueOf(vencidos)),
                cartao("Alertas Sociais", String.valueOf(alertasSociais)),
                cartao("Receita Validada", String.format("%.2f MT", receita)),
                cartao("Satisfação Média", avaliacoes.isEmpty() ? "Sem avaliações" : String.format("%.1f/5", satisfacao))
        );

        Map<String, IndicadorDepartamento> mapa = new LinkedHashMap<>();
        reclamacoes.forEach(r -> adicionar(mapa, vazio(r.getResponsavel(), "Atendimento Geral"), r.getEstado(), r.getPrioridade()));
        denuncias.forEach(d -> adicionar(mapa, vazio(d.getDepartamento(), "Fiscalização"), d.getEstado(), d.getPrioridade()));
        requerimentos.forEach(r -> adicionar(mapa, vazio(r.getDepartamento(), "Atendimento Geral"), r.getEstado(), r.getPrioridade()));
        ordens.forEach(o -> adicionar(mapa, vazio(o.getDepartamento(), "Campo"), o.getEstado(), o.getPrioridade()));
        licencas.forEach(l -> adicionar(mapa, "Licenciamento", l.getEstado(), "Média"));
        taxas.forEach(t -> adicionar(mapa, "Finanças", t.getEstado(), "Média"));
        passes.forEach(p -> adicionar(mapa, "Transporte Urbano", p.getEstado(), "Média"));
        vulneraveis.forEach(v -> adicionar(mapa, "Apoio Social", v.getEstadoBemEstar(), "Alta"));

        tabelaDepartamentos.setItems(FXCollections.observableArrayList(mapa.values()));
    }

    private int contarPendentes(List<Reclamacao> reclamacoes, List<Denuncia> denuncias, List<Licenca> licencas,
                               List<RequerimentoMunicipal> requerimentos, List<OrdemTrabalho> ordens,
                               List<Taxa> taxas, List<PasseTransporte> passes, List<RegistoVulneravel> vulneraveis) {
        return (int) (reclamacoes.stream().filter(r -> pendente(r.getEstado())).count()
                + denuncias.stream().filter(d -> pendente(d.getEstado())).count()
                + licencas.stream().filter(l -> pendente(l.getEstado())).count()
                + requerimentos.stream().filter(r -> pendente(r.getEstado())).count()
                + ordens.stream().filter(o -> pendente(o.getEstado())).count()
                + taxas.stream().filter(t -> "Pagamento submetido".equalsIgnoreCase(t.getEstado())).count()
                + passes.stream().filter(p -> "Pagamento submetido".equalsIgnoreCase(p.getEstado())).count()
                + vulneraveis.stream().filter(v -> "Alerta gerado".equalsIgnoreCase(v.getEstadoBemEstar())).count());
    }

    private void adicionar(Map<String, IndicadorDepartamento> mapa, String departamento, String estado, String prioridade) {
        IndicadorDepartamento indicador = mapa.computeIfAbsent(departamento, IndicadorDepartamento::new);
        indicador.registar(estado, prioridade);
    }

    private boolean pendente(String estado) {
        if (estado == null) return true;
        String e = estado.toLowerCase();
        return !(e.contains("resol") || e.contains("conclu") || e.contains("aprov")
                || e.contains("rejeit") || e.contains("cancel") || e.contains("atendido")
                || e.contains("ativo") || e.contains("arquiv") || e.contains("paga"));
    }

    private boolean vencido(String data) {
        try {
            return LocalDate.parse(data).isBefore(LocalDate.now());
        } catch (DateTimeParseException e) {
            return false;
        }
    }

    private String vazio(String valor, String padrao) {
        return valor == null || valor.isBlank() ? padrao : valor;
    }

    private VBox cartao(String rotulo, String valor) {
        Label lblValor = new Label(valor);
        lblValor.setStyle("-fx-font-size: 22px; -fx-font-weight: bold;");
        Label lblRotulo = new Label(rotulo);
        VBox caixa = new VBox(4, lblValor, lblRotulo);
        caixa.setPadding(new Insets(12));
        caixa.setStyle("-fx-background-color: #f4f7fb; -fx-border-color: #d0d7de; -fx-background-radius: 8; -fx-border-radius: 8;");
        caixa.setPrefWidth(190);
        return caixa;
    }

    private TableColumn<IndicadorDepartamento, String> coluna(String titulo, java.util.function.Function<IndicadorDepartamento, String> extrator) {
        TableColumn<IndicadorDepartamento, String> col = new TableColumn<>(titulo);
        col.setCellValueFactory(cell -> new javafx.beans.property.SimpleStringProperty(extrator.apply(cell.getValue())));
        return col;
    }

    public static class IndicadorDepartamento {
        private final String departamento;
        private int pendentes;
        private int concluidos;
        private int altas;

        public IndicadorDepartamento(String departamento) {
            this.departamento = departamento;
        }

        public void registar(String estado, String prioridade) {
            String e = estado == null ? "" : estado.toLowerCase();
            if (e.contains("resol") || e.contains("conclu") || e.contains("aprov")
                    || e.contains("ativo") || e.contains("atendido") || e.contains("paga")) {
                concluidos++;
            } else {
                pendentes++;
            }
            if ("Alta".equalsIgnoreCase(prioridade)) {
                altas++;
            }
        }

        public String getDepartamento() { return departamento; }
        public int getPendentes() { return pendentes; }
        public int getConcluidos() { return concluidos; }
        public int getAltas() { return altas; }
        public String getTaxaConclusao() {
            int total = pendentes + concluidos;
            if (total == 0) return "0%";
            return Math.round(concluidos * 100.0 / total) + "%";
        }
    }
}
