package ui;

import core.Auditoria;
import core.RepositorioFicheiro;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import model.*;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class PainelTransparenciaRelatorio extends BorderPane {

    private final TextArea texto = new TextArea();
    private final DateTimeFormatter formato = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    public PainelTransparenciaRelatorio() {
        Label titulo = new Label("Transparência, SLA e Relatório Executivo");
        titulo.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");
        Label subtitulo = new Label("Gera uma leitura executiva dos dados atuais e permite publicar resumo como aviso público.");
        subtitulo.setStyle("-fx-text-fill: #555;");

        texto.setWrapText(true);
        texto.setPrefRowCount(22);

        Button botaoGerar = new Button("Gerar Relatório");
        botaoGerar.setOnAction(e -> gerarRelatorio());
        Button botaoPublicar = new Button("Publicar Resumo aos Cidadãos");
        botaoPublicar.setOnAction(e -> publicarResumo());

        VBox topo = new VBox(6, titulo, subtitulo);
        topo.setPadding(new Insets(15, 15, 0, 15));
        HBox rodape = new HBox(10, botaoGerar, botaoPublicar);
        rodape.setPadding(new Insets(10));

        setTop(topo);
        setCenter(texto);
        setBottom(rodape);
        BorderPane.setMargin(texto, new Insets(10, 15, 0, 15));

        gerarRelatorio();
    }

    private void gerarRelatorio() {
        List<Cidadao> cidadaos = new RepositorioFicheiro<>("cidadaos.txt", Cidadao::paraLinha, Cidadao::fromLinha).listarTodos();
        List<Reclamacao> reclamacoes = new RepositorioFicheiro<>("reclamacoes.txt", Reclamacao::paraLinha, Reclamacao::fromLinha).listarTodos();
        List<Denuncia> denuncias = new RepositorioFicheiro<>("denuncias.txt", Denuncia::paraLinha, Denuncia::fromLinha).listarTodos();
        List<Licenca> licencas = new RepositorioFicheiro<>("licencas.txt", Licenca::paraLinha, Licenca::fromLinha).listarTodos();
        List<RequerimentoMunicipal> requerimentos = new RepositorioFicheiro<>("requerimentos.txt", RequerimentoMunicipal::paraLinha, RequerimentoMunicipal::fromLinha).listarTodos();
        List<OrdemTrabalho> ordens = new RepositorioFicheiro<>("ordens_trabalho.txt", OrdemTrabalho::paraLinha, OrdemTrabalho::fromLinha).listarTodos();
        List<Taxa> taxas = new RepositorioFicheiro<>("taxas.txt", Taxa::paraLinha, Taxa::fromLinha).listarTodos();
        List<PasseTransporte> passes = new RepositorioFicheiro<>("passes_transporte.txt", PasseTransporte::paraLinha, PasseTransporte::fromLinha).listarTodos();
        List<AvaliacaoServico> avaliacoes = new RepositorioFicheiro<>("avaliacoes_servico.txt", AvaliacaoServico::paraLinha, AvaliacaoServico::fromLinha).listarTodos();

        long processosPendentes = reclamacoes.stream().filter(r -> pendente(r.getEstado())).count()
                + denuncias.stream().filter(d -> pendente(d.getEstado())).count()
                + licencas.stream().filter(l -> pendente(l.getEstado())).count()
                + requerimentos.stream().filter(r -> pendente(r.getEstado())).count()
                + ordens.stream().filter(o -> pendente(o.getEstado())).count()
                + taxas.stream().filter(t -> "Pagamento submetido".equalsIgnoreCase(t.getEstado())).count()
                + passes.stream().filter(p -> "Pagamento submetido".equalsIgnoreCase(p.getEstado())).count();

        long concluidos = reclamacoes.stream().filter(r -> !pendente(r.getEstado())).count()
                + denuncias.stream().filter(d -> !pendente(d.getEstado())).count()
                + licencas.stream().filter(l -> !pendente(l.getEstado())).count()
                + requerimentos.stream().filter(r -> !pendente(r.getEstado())).count()
                + ordens.stream().filter(o -> !pendente(o.getEstado())).count();

        double receita = taxas.stream().filter(t -> t.getEstado().toLowerCase().contains("aprov") || t.getEstado().equalsIgnoreCase("Paga"))
                .mapToDouble(Taxa::getValor).sum()
                + passes.stream().filter(p -> "Ativo".equalsIgnoreCase(p.getEstado())).mapToDouble(PasseTransporte::getValor).sum();
        double satisfacao = avaliacoes.isEmpty() ? 0 : avaliacoes.stream().mapToInt(AvaliacaoServico::getClassificacao).average().orElse(0);

        texto.setText("RELATÓRIO EXECUTIVO SMARTCITY\n"
                + "Gerado em: " + LocalDateTime.now().format(formato) + "\n\n"
                + "1. Base de cidadãos\n"
                + "- Cidadãos registados: " + cidadaos.size() + "\n\n"
                + "2. Procura e execução municipal\n"
                + "- Processos pendentes/backlog: " + processosPendentes + "\n"
                + "- Processos concluídos/decididos: " + concluidos + "\n"
                + "- Reclamações registadas: " + reclamacoes.size() + "\n"
                + "- Denúncias registadas: " + denuncias.size() + "\n"
                + "- Requerimentos gerais: " + requerimentos.size() + "\n"
                + "- Ordens de trabalho: " + ordens.size() + "\n\n"
                + "3. Receita e mobilidade\n"
                + "- Receita municipal validada: " + String.format("%.2f MT", receita) + "\n"
                + "- Passes de transporte registados: " + passes.size() + "\n\n"
                + "4. Qualidade de serviço\n"
                + "- Avaliações recebidas: " + avaliacoes.size() + "\n"
                + "- Satisfação média: " + (avaliacoes.isEmpty() ? "sem avaliações" : String.format("%.1f/5", satisfacao)) + "\n\n"
                + "5. Leitura de gestão\n"
                + "- Prioridade imediata: reduzir o backlog operacional e validar pagamentos submetidos.\n"
                + "- Prioridade social: acompanhar alertas vulneráveis e denúncias de risco.\n"
                + "- Prioridade política: publicar resultados periódicos para confiança e transparência.");
    }

    private void publicarResumo() {
        String resumo = texto.getText();
        if (resumo.length() > 450) {
            resumo = resumo.substring(0, 450) + "...";
        }
        RepositorioFicheiro<Notificacao> repo =
                new RepositorioFicheiro<>("notificacoes.txt", Notificacao::paraLinha, Notificacao::fromLinha);
        int id = repo.proximoId(Notificacao::getId);
        repo.adicionar(new Notificacao(id, "TODOS", "Resumo executivo municipal: " + resumo.replace("\n", " "),
                LocalDateTime.now().format(formato), false));
        Auditoria.registar("PUBLICAR_RELATORIO", "Resumo executivo publicado aos cidadãos.");
    }

    private boolean pendente(String estado) {
        if (estado == null) return true;
        String e = estado.toLowerCase();
        return !(e.contains("resol") || e.contains("conclu") || e.contains("aprov")
                || e.contains("rejeit") || e.contains("cancel") || e.contains("atendido")
                || e.contains("ativo") || e.contains("arquiv") || e.contains("paga"));
    }
}
