package ui;

import core.RepositorioFicheiro;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.PieChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import model.*;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class PainelDashboard extends BorderPane {

    private final FlowPane cartoes = new FlowPane(15, 15);
    private final PieChart graficoReclamacoes = new PieChart();
    private final BarChart<String, Number> graficoLicencas;

    public PainelDashboard() {
        Label titulo = new Label("Estatísticas e Relatórios (Dashboard)");
        titulo.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");

        CategoryAxis eixoX = new CategoryAxis();
        NumberAxis eixoY = new NumberAxis();
        graficoLicencas = new BarChart<>(eixoX, eixoY);
        graficoLicencas.setTitle("Licenças por Estado");
        graficoLicencas.setLegendVisible(false);
        graficoLicencas.setPrefHeight(300);

        graficoReclamacoes.setTitle("Reclamações por Estado");
        graficoReclamacoes.setPrefHeight(300);

        HBox graficos = new HBox(20, graficoLicencas, graficoReclamacoes);
        HBox.setHgrow(graficoLicencas, javafx.scene.layout.Priority.ALWAYS);
        HBox.setHgrow(graficoReclamacoes, javafx.scene.layout.Priority.ALWAYS);

        Button btnActualizar = new Button("Actualizar Estatísticas");
        btnActualizar.setOnAction(e -> carregarEstatisticas());

        VBox topo = new VBox(10, titulo, cartoes);
        topo.setPadding(new Insets(15));

        VBox centro = new VBox(20, graficos);
        centro.setPadding(new Insets(0, 15, 15, 15));

        setTop(topo);
        setCenter(centro);
        setBottom(new HBox(btnActualizar));
        BorderPane.setMargin(btnActualizar, new Insets(10, 15, 15, 15));

        carregarEstatisticas();
    }

    private void carregarEstatisticas() {
        cartoes.getChildren().clear();

        int nCidadaos = new RepositorioFicheiro<>("cidadaos.txt", Cidadao::paraLinha, Cidadao::fromLinha).listarTodos().size();
        List<Licenca> licencas = new RepositorioFicheiro<>("licencas.txt", Licenca::paraLinha, Licenca::fromLinha).listarTodos();
        List<Reclamacao> reclamacoes = new RepositorioFicheiro<>("reclamacoes.txt", Reclamacao::paraLinha, Reclamacao::fromLinha).listarTodos();
        List<Denuncia> denuncias = new RepositorioFicheiro<>("denuncias.txt", Denuncia::paraLinha, Denuncia::fromLinha).listarTodos();
        List<OrdemTrabalho> ordens = new RepositorioFicheiro<>("ordens_trabalho.txt", OrdemTrabalho::paraLinha, OrdemTrabalho::fromLinha).listarTodos();
        List<ConsultaPublica> consultas = new RepositorioFicheiro<>("consultas_publicas.txt", ConsultaPublica::paraLinha, ConsultaPublica::fromLinha).listarTodos();
        List<RegistoVulneravel> vulneraveis = new RepositorioFicheiro<>("vulneraveis.txt", RegistoVulneravel::paraLinha, RegistoVulneravel::fromLinha).listarTodos();
        List<RequerimentoMunicipal> requerimentos = new RepositorioFicheiro<>("requerimentos.txt", RequerimentoMunicipal::paraLinha, RequerimentoMunicipal::fromLinha).listarTodos();
        List<PasseTransporte> passes = new RepositorioFicheiro<>("passes_transporte.txt", PasseTransporte::paraLinha, PasseTransporte::fromLinha).listarTodos();
        List<AvaliacaoServico> avaliacoes = new RepositorioFicheiro<>("avaliacoes_servico.txt", AvaliacaoServico::paraLinha, AvaliacaoServico::fromLinha).listarTodos();
        int nObras = new RepositorioFicheiro<>("obras.txt", ObraPublica::paraLinha, ObraPublica::fromLinha).listarTodos().size();
        int nEmergencias = new RepositorioFicheiro<>("emergencias.txt", Emergencia::paraLinha, Emergencia::fromLinha).listarTodos().size();
        int nTaxasPendentes = (int) new RepositorioFicheiro<>("taxas.txt", Taxa::paraLinha, Taxa::fromLinha).listarTodos()
                .stream().filter(t -> "Pendente".equals(t.getEstado())).count();
        int nOrdensPendentes = (int) ordens.stream().filter(o -> !"Concluída".equalsIgnoreCase(o.getEstado())).count();
        int nConsultasAbertas = (int) consultas.stream().filter(c -> "Aberta".equalsIgnoreCase(c.getEstado())).count();
        int nAlertasSociais = (int) vulneraveis.stream().filter(v -> "Alerta gerado".equalsIgnoreCase(v.getEstadoBemEstar())).count();
        int nPassesActivos = (int) passes.stream().filter(p -> "Ativo".equalsIgnoreCase(p.getEstado())).count();
        double satisfacaoMedia = avaliacoes.stream().mapToInt(AvaliacaoServico::getClassificacao).average().orElse(0);

        cartoes.getChildren().addAll(
                cartao("Cidadãos Registados", String.valueOf(nCidadaos)),
                cartao("Licenças Emitidas", String.valueOf(licencas.size())),
                cartao("Requerimentos", String.valueOf(requerimentos.size())),
                cartao("Reclamações Totais", String.valueOf(reclamacoes.size())),
                cartao("Denúncias Recebidas", String.valueOf(denuncias.size())),
                cartao("Ordens Pendentes", String.valueOf(nOrdensPendentes)),
                cartao("Obras Públicas", String.valueOf(nObras)),
                cartao("Emergências Registadas", String.valueOf(nEmergencias)),
                cartao("Taxas Pendentes", String.valueOf(nTaxasPendentes)),
                cartao("Consultas Abertas", String.valueOf(nConsultasAbertas)),
                cartao("Alertas Sociais", String.valueOf(nAlertasSociais)),
                cartao("Passes Ativos", String.valueOf(nPassesActivos)),
                cartao("Satisfação Média", avaliacoes.isEmpty() ? "Sem avaliações" : String.format("%.1f/5", satisfacaoMedia))
        );

        Map<String, Long> porEstadoLicenca = licencas.stream()
                .collect(Collectors.groupingBy(Licenca::getEstado, Collectors.counting()));
        graficoLicencas.getData().clear();
        XYChart.Series<String, Number> serieLicencas = new XYChart.Series<>();
        porEstadoLicenca.forEach((estado, total) -> serieLicencas.getData().add(new XYChart.Data<>(estado, total)));
        graficoLicencas.getData().add(serieLicencas);

        Map<String, Long> porEstadoReclamacao = reclamacoes.stream()
                .collect(Collectors.groupingBy(Reclamacao::getEstado, Collectors.counting()));
        graficoReclamacoes.setData(FXCollections.observableArrayList(
                porEstadoReclamacao.entrySet().stream()
                        .map(entrada -> new PieChart.Data(entrada.getKey() + " (" + entrada.getValue() + ")", entrada.getValue()))
                        .collect(Collectors.toList())
        ));
    }

    private VBox cartao(String rotulo, String valor) {
        Label lblValor = new Label(valor);
        lblValor.setStyle("-fx-font-size: 26px; -fx-font-weight: bold;");
        Label lblRotulo = new Label(rotulo);
        VBox caixa = new VBox(5, lblValor, lblRotulo);
        caixa.setPadding(new Insets(15));
        caixa.setStyle("-fx-background-color: #f0f4f8; -fx-background-radius: 8; -fx-border-color: #d0d7de; -fx-border-radius: 8;");
        caixa.setPrefWidth(200);
        return caixa;
    }
}
