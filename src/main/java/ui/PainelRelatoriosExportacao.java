package ui;

import core.ExportadorRelatorios;
import core.RepositorioFicheiro;
import javafx.geometry.Insets;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import model.*;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class PainelRelatoriosExportacao extends BorderPane {

    private final ComboBox<String> comboTipo = new ComboBox<>();
    private final TextArea previa = new TextArea();
    private List<String[]> csvActual = new ArrayList<>();
    private List<String> pdfActual = new ArrayList<>();

    public PainelRelatoriosExportacao() {
        Label titulo = new Label("Relatórios e Exportação");
        titulo.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");
        Label subtitulo = new Label("Gere relatórios em CSV e PDF simples para apresentação, arquivo e transparência.");
        subtitulo.setStyle("-fx-text-fill: #555;");

        comboTipo.getItems().setAll("Reclamações", "Financeiro", "Obras", "Licenças", "Denúncias", "Passes", "Produtividade");
        comboTipo.setValue("Reclamações");
        comboTipo.setOnAction(e -> gerarPrevia());

        previa.setWrapText(true);
        previa.setPrefRowCount(24);

        Button botaoGerar = new Button("Gerar Prévia");
        botaoGerar.setOnAction(e -> gerarPrevia());
        Button botaoCsv = new Button("Exportar CSV");
        botaoCsv.setOnAction(e -> exportarCsv());
        Button botaoPdf = new Button("Exportar PDF");
        botaoPdf.setOnAction(e -> exportarPdf());

        VBox topo = new VBox(6, titulo, subtitulo, new HBox(10, new Label("Tipo:"), comboTipo, botaoGerar));
        topo.setPadding(new Insets(15, 15, 0, 15));
        HBox rodape = new HBox(10, botaoCsv, botaoPdf);
        rodape.setPadding(new Insets(10));

        setTop(topo);
        setCenter(previa);
        setBottom(rodape);
        BorderPane.setMargin(previa, new Insets(10, 15, 0, 15));

        gerarPrevia();
    }

    private void gerarPrevia() {
        csvActual = new ArrayList<>();
        pdfActual = new ArrayList<>();
        String tipo = comboTipo.getValue();
        switch (tipo) {
            case "Financeiro": financeiro(); break;
            case "Obras": obras(); break;
            case "Licenças": licencas(); break;
            case "Denúncias": denuncias(); break;
            case "Passes": passes(); break;
            case "Produtividade": produtividade(); break;
            default: reclamacoes(); break;
        }
        previa.setText(String.join("\n", pdfActual));
    }

    private void reclamacoes() {
        csvActual.add(new String[]{"ID", "Cidadão", "Categoria", "Estado", "Prioridade", "Responsável", "Data", "Bairro", "Distrito", "Coordenadas"});
        pdfActual.add("RELATÓRIO DE RECLAMAÇÕES");
        for (Reclamacao r : new RepositorioFicheiro<>("reclamacoes.txt", Reclamacao::paraLinha, Reclamacao::fromLinha).listarTodos()) {
            csvActual.add(new String[]{String.valueOf(r.getId()), r.getCidadaoNome(), r.getCategoria(), r.getEstado(),
                    r.getPrioridade(), r.getResponsavel(), r.getData(), r.getBairro(), r.getDistrito(), r.getCoordenadas()});
            pdfActual.add("REC-" + fmt(r.getId()) + " | " + r.getCategoria() + " | " + r.getEstado()
                    + " | " + r.getPrioridade() + " | " + r.getCidadaoNome());
        }
    }

    private void financeiro() {
        csvActual.add(new String[]{"Tipo", "ID", "Cidadão", "Descrição", "Valor", "Estado", "Referência"});
        pdfActual.add("RELATÓRIO FINANCEIRO");
        double total = 0;
        for (Taxa t : new RepositorioFicheiro<>("taxas.txt", Taxa::paraLinha, Taxa::fromLinha).listarTodos()) {
            csvActual.add(new String[]{"Taxa", String.valueOf(t.getId()), t.getCidadaoNome(), t.getDescricao(),
                    String.valueOf(t.getValor()), t.getEstado(), t.getReferenciaPagamento()});
            if (t.getEstado().toLowerCase().contains("aprov") || t.getEstado().equalsIgnoreCase("Paga")) total += t.getValor();
        }
        for (PasseTransporte p : new RepositorioFicheiro<>("passes_transporte.txt", PasseTransporte::paraLinha, PasseTransporte::fromLinha).listarTodos()) {
            csvActual.add(new String[]{"Passe", String.valueOf(p.getId()), p.getCidadaoNome(), p.getTipoPasse(),
                    String.valueOf(p.getValor()), p.getEstado(), p.getReferenciaPagamento()});
            if ("Ativo".equalsIgnoreCase(p.getEstado())) total += p.getValor();
        }
        pdfActual.add("Receita validada: " + String.format("%.2f MT", total));
        pdfActual.add("Linhas exportáveis: " + Math.max(0, csvActual.size() - 1));
    }

    private void obras() {
        csvActual.add(new String[]{"ID", "Nome", "Localização", "Estado", "Data Início", "Data Fim"});
        pdfActual.add("RELATÓRIO DE OBRAS");
        for (ObraPublica o : new RepositorioFicheiro<>("obras.txt", ObraPublica::paraLinha, ObraPublica::fromLinha).listarTodos()) {
            csvActual.add(new String[]{String.valueOf(o.getId()), o.getNome(), o.getLocalizacao(), o.getEstado(), o.getDataInicio(), o.getDataFimPrevista()});
            pdfActual.add("OBR-" + fmt(o.getId()) + " | " + o.getNome() + " | " + o.getEstado() + " | " + o.getLocalizacao());
        }
    }

    private void licencas() {
        csvActual.add(new String[]{"ID", "Tipo", "Requerente", "Estado", "Data Pedido", "Data Emissão", "Código Validação"});
        pdfActual.add("RELATÓRIO DE LICENÇAS");
        for (Licenca l : new RepositorioFicheiro<>("licencas.txt", Licenca::paraLinha, Licenca::fromLinha).listarTodos()) {
            csvActual.add(new String[]{String.valueOf(l.getId()), l.getTipo(), l.getRequerente(), l.getEstado(),
                    l.getDataPedido(), l.getDataEmissao(), l.getCodigoValidacao()});
            pdfActual.add("LIC-" + fmt(l.getId()) + " | " + l.getTipo() + " | " + l.getEstado()
                    + " | QR: " + l.getCodigoValidacao());
        }
    }

    private void denuncias() {
        csvActual.add(new String[]{"ID", "Cidadão", "Categoria", "Localização", "Estado", "Prioridade", "Departamento"});
        pdfActual.add("RELATÓRIO DE DENÚNCIAS");
        for (Denuncia d : new RepositorioFicheiro<>("denuncias.txt", Denuncia::paraLinha, Denuncia::fromLinha).listarTodos()) {
            csvActual.add(new String[]{String.valueOf(d.getId()), d.getCidadaoVisivel(), d.getCategoria(),
                    d.getLocalizacao(), d.getEstado(), d.getPrioridade(), d.getDepartamento()});
            pdfActual.add("DEN-" + fmt(d.getId()) + " | " + d.getCategoria() + " | " + d.getEstado());
        }
    }

    private void passes() {
        csvActual.add(new String[]{"ID", "Cidadão", "Tipo", "Zona", "Valor", "Estado", "Validade"});
        pdfActual.add("RELATÓRIO DE PASSES");
        for (PasseTransporte p : new RepositorioFicheiro<>("passes_transporte.txt", PasseTransporte::paraLinha, PasseTransporte::fromLinha).listarTodos()) {
            csvActual.add(new String[]{String.valueOf(p.getId()), p.getCidadaoNome(), p.getTipoPasse(),
                    p.getZona(), String.valueOf(p.getValor()), p.getEstado(), p.getValidadeInicio() + " a " + p.getValidadeFim()});
            pdfActual.add("PAS-" + fmt(p.getId()) + " | " + p.getCidadaoNome() + " | " + p.getEstado());
        }
    }

    private void produtividade() {
        csvActual.add(new String[]{"Serviço", "Média Avaliação", "Total Avaliações"});
        pdfActual.add("RANKING DOS SERVIÇOS");
        java.util.Map<String, List<AvaliacaoServico>> porServico = new java.util.LinkedHashMap<>();
        for (AvaliacaoServico a : new RepositorioFicheiro<>("avaliacoes_servico.txt", AvaliacaoServico::paraLinha, AvaliacaoServico::fromLinha).listarTodos()) {
            porServico.computeIfAbsent(a.getServico(), k -> new ArrayList<>()).add(a);
        }
        porServico.forEach((servico, avaliacoes) -> {
            double media = avaliacoes.stream().mapToInt(AvaliacaoServico::getClassificacao).average().orElse(0);
            csvActual.add(new String[]{servico, String.format("%.1f", media), String.valueOf(avaliacoes.size())});
            pdfActual.add(servico + " | " + estrelas(media) + " | " + String.format("%.1f/5", media));
        });
        if (porServico.isEmpty()) pdfActual.add("Ainda não existem avaliações.");
    }

    private void exportarCsv() {
        Path ficheiro = ExportadorRelatorios.exportarCsv(comboTipo.getValue().toLowerCase().replace("ç", "c"), csvActual);
        mostrar("CSV exportado para: " + ficheiro.toAbsolutePath());
    }

    private void exportarPdf() {
        Path ficheiro = ExportadorRelatorios.exportarPdfSimples(comboTipo.getValue().toLowerCase().replace("ç", "c"),
                "Relatório SmartCity - " + comboTipo.getValue(), pdfActual);
        mostrar("PDF exportado para: " + ficheiro.toAbsolutePath());
    }

    private String fmt(int id) { return String.format("%06d", id); }

    private String estrelas(double media) {
        int cheias = (int) Math.round(media);
        return "★★★★★".substring(0, Math.max(0, Math.min(5, cheias))) + "☆☆☆☆☆".substring(0, 5 - Math.max(0, Math.min(5, cheias)));
    }

    private void mostrar(String mensagem) {
        Alert alerta = new Alert(Alert.AlertType.INFORMATION, mensagem, ButtonType.OK);
        alerta.setHeaderText(null);
        alerta.showAndWait();
    }
}
