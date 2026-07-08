package ui;

import core.Auditoria;
import core.Historico;
import core.Notificador;
import core.RepositorioFicheiro;
import core.Sessao;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import model.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class PainelCentralOperacional extends BorderPane {

    private final TableView<TarefaOperacional> tabela = new TableView<>();

    public PainelCentralOperacional() {
        Label titulo = new Label("Central Operacional — Fila Única de Trabalho");
        titulo.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");
        Label subtitulo = new Label("Pendências cruzadas de todos os módulos, para o funcionário agir sem procurar aba por aba.");
        subtitulo.setStyle("-fx-text-fill: #555;");

        tabela.getColumns().setAll(List.of(
                coluna("Prioridade", TarefaOperacional::getPrioridade),
                coluna("Referência", TarefaOperacional::getReferencia),
                coluna("Tipo", TarefaOperacional::getTipo),
                coluna("Cidadão", TarefaOperacional::getCidadao),
                coluna("Departamento", TarefaOperacional::getDepartamento),
                coluna("Estado", TarefaOperacional::getEstado),
                coluna("Prazo/Data", TarefaOperacional::getPrazo),
                coluna("Resumo", TarefaOperacional::getResumo)
        ));
        tabela.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        tabela.setPlaceholder(new Label("Sem pendências operacionais."));

        Button botaoAssumir = new Button("Assumir / Em Tratamento");
        botaoAssumir.setOnAction(e -> tratarSeleccionada(false));
        Button botaoConcluir = new Button("Concluir / Aprovar");
        botaoConcluir.setOnAction(e -> tratarSeleccionada(true));
        Button botaoActualizar = new Button("Actualizar");
        botaoActualizar.setOnAction(e -> carregar());

        VBox topo = new VBox(6, titulo, subtitulo);
        topo.setPadding(new Insets(15, 15, 0, 15));
        HBox rodape = new HBox(10, botaoAssumir, botaoConcluir, botaoActualizar);
        rodape.setPadding(new Insets(10));

        setTop(topo);
        setCenter(tabela);
        setBottom(rodape);
        BorderPane.setMargin(tabela, new Insets(10, 15, 0, 15));

        carregar();
    }

    private void carregar() {
        List<TarefaOperacional> tarefas = new ArrayList<>();

        new RepositorioFicheiro<>("licencas.txt", Licenca::paraLinha, Licenca::fromLinha).listarTodos().stream()
                .filter(l -> pendente(l.getEstado()))
                .forEach(l -> tarefas.add(new TarefaOperacional("LICENCA", l.getId(), "LIC-" + fmt(l.getId()),
                        "Licença", l.getRequerente(), "Licenciamento", prioridadeEstado(l.getEstado()),
                        l.getEstado(), l.getDataPedido(), l.getTipo() + " — " + l.getDescricao())));

        new RepositorioFicheiro<>("reclamacoes.txt", Reclamacao::paraLinha, Reclamacao::fromLinha).listarTodos().stream()
                .filter(r -> pendente(r.getEstado()))
                .forEach(r -> tarefas.add(new TarefaOperacional("RECLAMACAO", r.getId(), "REC-" + fmt(r.getId()),
                        "Reclamação", r.getCidadaoNome(), vazio(r.getResponsavel(), "Atendimento Geral"),
                        r.getPrioridade(), r.getEstado(), r.getData(), r.getCategoria() + " — " + r.getDescricao())));

        new RepositorioFicheiro<>("denuncias.txt", Denuncia::paraLinha, Denuncia::fromLinha).listarTodos().stream()
                .filter(d -> pendente(d.getEstado()))
                .forEach(d -> tarefas.add(new TarefaOperacional("DENUNCIA", d.getId(), "DEN-" + fmt(d.getId()),
                        "Denúncia", d.getCidadaoVisivel(), vazio(d.getDepartamento(), "Fiscalização"),
                        d.getPrioridade(), d.getEstado(), d.getData(), d.getCategoria() + " — " + d.getLocalizacao())));

        new RepositorioFicheiro<>("requerimentos.txt", RequerimentoMunicipal::paraLinha, RequerimentoMunicipal::fromLinha).listarTodos().stream()
                .filter(r -> pendente(r.getEstado()))
                .forEach(r -> tarefas.add(new TarefaOperacional("REQUERIMENTO", r.getId(), "REQ-" + fmt(r.getId()),
                        "Requerimento", r.getCidadaoNome(), vazio(r.getDepartamento(), "Atendimento Geral"),
                        r.getPrioridade(), r.getEstado(), r.getDataLimite(), r.getServico() + " — " + r.getDescricao())));

        new RepositorioFicheiro<>("ordens_trabalho.txt", OrdemTrabalho::paraLinha, OrdemTrabalho::fromLinha).listarTodos().stream()
                .filter(o -> pendente(o.getEstado()))
                .forEach(o -> tarefas.add(new TarefaOperacional("ORDEM_TRABALHO", o.getId(), "OT-" + fmt(o.getId()),
                        "Ordem Trabalho", vazio(o.getCidadaoOrigem(), "-"), vazio(o.getDepartamento(), "Campo"),
                        o.getPrioridade(), o.getEstado(), o.getDataCriacao(), o.getTarefa())));

        new RepositorioFicheiro<>("atendimentos_video.txt", AtendimentoVideo::paraLinha, AtendimentoVideo::fromLinha).listarTodos().stream()
                .filter(a -> pendente(a.getEstado()))
                .forEach(a -> tarefas.add(new TarefaOperacional("ATENDIMENTO_VIDEO", a.getId(), "VID-" + fmt(a.getId()),
                        "Balcão Vídeo", a.getCidadaoNome(), "Atendimento", "Média", a.getEstado(),
                        a.getDataAgendada(), a.getAssunto())));

        new RepositorioFicheiro<>("vulneraveis.txt", RegistoVulneravel::paraLinha, RegistoVulneravel::fromLinha).listarTodos().stream()
                .filter(v -> "Alerta gerado".equalsIgnoreCase(v.getEstadoBemEstar()) || "Em visita".equalsIgnoreCase(v.getEstadoBemEstar()))
                .forEach(v -> tarefas.add(new TarefaOperacional("APOIO_SOCIAL", v.getId(), "SOC-" + fmt(v.getId()),
                        "Apoio Social", v.getCidadaoNome(), "Apoio Social", "Alta", v.getEstadoBemEstar(),
                        v.getUltimaInteracao(), v.getCondicao() + " — " + v.getMorada())));

        new RepositorioFicheiro<>("taxas.txt", Taxa::paraLinha, Taxa::fromLinha).listarTodos().stream()
                .filter(t -> "Pagamento submetido".equalsIgnoreCase(t.getEstado()))
                .forEach(t -> tarefas.add(new TarefaOperacional("TAXA", t.getId(), "TAX-" + fmt(t.getId()),
                        "Pagamento", t.getCidadaoNome(), "Finanças", "Alta", t.getEstado(),
                        t.getDataPagamento(), t.getDescricao() + " — " + t.getReferenciaPagamento())));

        new RepositorioFicheiro<>("passes_transporte.txt", PasseTransporte::paraLinha, PasseTransporte::fromLinha).listarTodos().stream()
                .filter(p -> "Pagamento submetido".equalsIgnoreCase(p.getEstado()))
                .forEach(p -> tarefas.add(new TarefaOperacional("PASSE", p.getId(), "PAS-" + fmt(p.getId()),
                        "Passe", p.getCidadaoNome(), "Transporte Urbano", "Alta", p.getEstado(),
                        p.getDataPedido(), p.getTipoPasse() + " — " + p.getZona())));

        tarefas.sort(Comparator.comparingInt((TarefaOperacional t) -> pesoPrioridade(t.getPrioridade()))
                .thenComparing(TarefaOperacional::getPrazo));
        tabela.setItems(FXCollections.observableArrayList(tarefas));
    }

    private void tratarSeleccionada(boolean concluir) {
        TarefaOperacional tarefa = tabela.getSelectionModel().getSelectedItem();
        if (tarefa == null) {
            mostrarAviso("Seleccione uma tarefa.");
            return;
        }
        String utilizador = Sessao.getInstancia().getUtilizadorActual() != null
                ? Sessao.getInstancia().getUtilizadorActual().getNome() : "Funcionário";

        switch (tarefa.getTipoRegisto()) {
            case "LICENCA": tratarLicenca(tarefa.getId(), concluir); break;
            case "RECLAMACAO": tratarReclamacao(tarefa.getId(), concluir); break;
            case "DENUNCIA": tratarDenuncia(tarefa.getId(), concluir); break;
            case "REQUERIMENTO": tratarRequerimento(tarefa.getId(), concluir, utilizador); break;
            case "ORDEM_TRABALHO": tratarOrdem(tarefa.getId(), concluir, utilizador); break;
            case "ATENDIMENTO_VIDEO": tratarAtendimento(tarefa.getId(), concluir); break;
            case "APOIO_SOCIAL": tratarApoioSocial(tarefa.getId(), concluir); break;
            case "TAXA": tratarTaxa(tarefa.getId(), concluir); break;
            case "PASSE": tratarPasse(tarefa.getId(), concluir); break;
            default: mostrarAviso("Tipo de tarefa não reconhecido.");
        }
        carregar();
    }

    private void tratarLicenca(int id, boolean concluir) {
        RepositorioFicheiro<Licenca> repo = new RepositorioFicheiro<>("licencas.txt", Licenca::paraLinha, Licenca::fromLinha);
        repo.listarTodos().stream().filter(l -> l.getId() == id).findFirst().ifPresent(l -> {
            String novoEstado = concluir ? "Aprovada" : "Em análise";
            Licenca nova = new Licenca(l.getId(), l.getTipo(), l.getRequerente(), l.getDescricao(), novoEstado,
                    l.getDataPedido(), concluir ? LocalDate.now().toString() : l.getDataEmissao());
            repo.actualizar(l, nova);
            registar("LICENCA", id, l.getEstado(), novoEstado, l.getRequerente());
        });
    }

    private void tratarReclamacao(int id, boolean concluir) {
        RepositorioFicheiro<Reclamacao> repo = new RepositorioFicheiro<>("reclamacoes.txt", Reclamacao::paraLinha, Reclamacao::fromLinha);
        repo.listarTodos().stream().filter(r -> r.getId() == id).findFirst().ifPresent(r -> {
            String novoEstado = concluir ? "Concluída" : "Em execução";
            Reclamacao nova = new Reclamacao(r.getId(), r.getCidadaoNome(), r.getCategoria(), r.getDescricao(),
                    novoEstado, r.getData(), r.getPrioridade(), r.getResponsavel(), r.getFoto(),
                    r.getBairro(), r.getDistrito(), r.getCoordenadas());
            repo.actualizar(r, nova);
            registar("RECLAMACAO", id, r.getEstado(), novoEstado, r.getCidadaoNome());
        });
    }

    private void tratarDenuncia(int id, boolean concluir) {
        RepositorioFicheiro<Denuncia> repo = new RepositorioFicheiro<>("denuncias.txt", Denuncia::paraLinha, Denuncia::fromLinha);
        repo.listarTodos().stream().filter(d -> d.getId() == id).findFirst().ifPresent(d -> {
            String novoEstado = concluir ? "Resolvida" : "Em análise";
            Denuncia nova = new Denuncia(d.getId(), d.getCidadaoNome(), d.getCategoria(), d.getDescricao(),
                    d.getLocalizacao(), novoEstado, d.getPrioridade(), d.getDepartamento(), d.getData(),
                    d.isAnonima(), d.getFoto());
            repo.actualizar(d, nova);
            registar("DENUNCIA", id, d.getEstado(), novoEstado, d.isAnonima() ? "" : d.getCidadaoNome());
        });
    }

    private void tratarRequerimento(int id, boolean concluir, String utilizador) {
        RepositorioFicheiro<RequerimentoMunicipal> repo =
                new RepositorioFicheiro<>("requerimentos.txt", RequerimentoMunicipal::paraLinha, RequerimentoMunicipal::fromLinha);
        repo.listarTodos().stream().filter(r -> r.getId() == id).findFirst().ifPresent(r -> {
            String novoEstado = concluir ? "Concluído" : "Em análise";
            RequerimentoMunicipal novo = new RequerimentoMunicipal(r.getId(), r.getCidadaoNome(), r.getServico(),
                    r.getDescricao(), r.getDocumentos(), r.getDepartamento(), r.getPrioridade(), novoEstado,
                    r.getDataPedido(), r.getDataLimite(), utilizador, r.getObservacoes());
            repo.actualizar(r, novo);
            registar("REQUERIMENTO", id, r.getEstado(), novoEstado, r.getCidadaoNome());
        });
    }

    private void tratarOrdem(int id, boolean concluir, String utilizador) {
        RepositorioFicheiro<OrdemTrabalho> repo =
                new RepositorioFicheiro<>("ordens_trabalho.txt", OrdemTrabalho::paraLinha, OrdemTrabalho::fromLinha);
        repo.listarTodos().stream().filter(o -> o.getId() == id).findFirst().ifPresent(o -> {
            String novoEstado = concluir ? "Concluída" : "Em execução";
            OrdemTrabalho nova = new OrdemTrabalho(o.getId(), o.getOrigemTipo(), o.getOrigemId(), o.getCidadaoOrigem(),
                    o.getDepartamento(), utilizador, o.getZona(), o.getTarefa(), novoEstado, o.getPrioridade(),
                    o.getDataCriacao(), o.getMateriais(), o.getFotoAntes(), o.getFotoDepois());
            repo.actualizar(o, nova);
            registar("ORDEM_TRABALHO", id, o.getEstado(), novoEstado, o.getCidadaoOrigem());
        });
    }

    private void tratarAtendimento(int id, boolean concluir) {
        RepositorioFicheiro<AtendimentoVideo> repo =
                new RepositorioFicheiro<>("atendimentos_video.txt", AtendimentoVideo::paraLinha, AtendimentoVideo::fromLinha);
        repo.listarTodos().stream().filter(a -> a.getId() == id).findFirst().ifPresent(a -> {
            String novoEstado = concluir ? "Atendido" : "Agendado";
            String agendamento = concluir ? a.getDataAgendada() : LocalDate.now().plusDays(1) + " 09:00";
            String link = a.getLink().isBlank() ? "https://meet.smartcity.local/VID-" + fmt(a.getId()) : a.getLink();
            AtendimentoVideo novo = new AtendimentoVideo(a.getId(), a.getCidadaoNome(), a.getAssunto(), a.getIdioma(),
                    a.isLinguaGestual(), a.getDataPedido(), agendamento, novoEstado, link, a.getObservacoes());
            repo.actualizar(a, novo);
            registar("ATENDIMENTO_VIDEO", id, a.getEstado(), novoEstado, a.getCidadaoNome());
        });
    }

    private void tratarApoioSocial(int id, boolean concluir) {
        RepositorioFicheiro<RegistoVulneravel> repo =
                new RepositorioFicheiro<>("vulneraveis.txt", RegistoVulneravel::paraLinha, RegistoVulneravel::fromLinha);
        repo.listarTodos().stream().filter(v -> v.getId() == id).findFirst().ifPresent(v -> {
            String novoEstado = concluir ? "Resolvido" : "Em visita";
            RegistoVulneravel novo = new RegistoVulneravel(v.getId(), v.getCidadaoNome(), v.getMorada(),
                    v.getContactoEmergencia(), v.getCondicao(), v.getPreferenciaAtendimento(),
                    concluir ? LocalDate.now().toString() : v.getUltimaInteracao(), concluir || v.isConsumoServicos24h(),
                    novoEstado, v.getObservacoes());
            repo.actualizar(v, novo);
            registar("APOIO_SOCIAL", id, v.getEstadoBemEstar(), novoEstado, v.getCidadaoNome());
        });
    }

    private void tratarTaxa(int id, boolean concluir) {
        if (!concluir) {
            mostrarAviso("Use Concluir/Aprovar para validar pagamentos submetidos.");
            return;
        }
        RepositorioFicheiro<Taxa> repo = new RepositorioFicheiro<>("taxas.txt", Taxa::paraLinha, Taxa::fromLinha);
        repo.listarTodos().stream().filter(t -> t.getId() == id).findFirst().ifPresent(t -> {
            Taxa nova = new Taxa(t.getId(), t.getDescricao(), t.getValor(), t.getCidadaoNome(),
                    "Pagamento aprovado", t.getDataPagamento(), t.getMetodoPagamento(),
                    t.getReferenciaPagamento(), t.getObservacoes());
            repo.actualizar(t, nova);
            registar("TAXA", id, t.getEstado(), "Pagamento aprovado", t.getCidadaoNome());
        });
    }

    private void tratarPasse(int id, boolean concluir) {
        if (!concluir) {
            mostrarAviso("Use Concluir/Aprovar para activar passes com pagamento submetido.");
            return;
        }
        RepositorioFicheiro<PasseTransporte> repo =
                new RepositorioFicheiro<>("passes_transporte.txt", PasseTransporte::paraLinha, PasseTransporte::fromLinha);
        repo.listarTodos().stream().filter(p -> p.getId() == id).findFirst().ifPresent(p -> {
            LocalDate inicio = LocalDate.now();
            LocalDate fim = inicio.plusDays(diasValidade(p.getTipoPasse()));
            PasseTransporte novo = new PasseTransporte(p.getId(), p.getCidadaoNome(), p.getTipoPasse(), p.getZona(),
                    p.getValor(), "Ativo", p.getDataPedido(), inicio.toString(), fim.toString(),
                    p.getMetodoPagamento(), p.getReferenciaPagamento(), p.getObservacoes());
            repo.actualizar(p, novo);
            registar("PASSE", id, p.getEstado(), "Ativo", p.getCidadaoNome());
        });
    }

    private void registar(String tipo, int id, String antigo, String novo, String cidadao) {
        Historico.registar(tipo, id, antigo, novo);
        if (cidadao != null && !cidadao.isBlank() && !cidadao.equalsIgnoreCase("Anónimo")) {
            Notificador.notificarCidadao(cidadao,
                    "O processo " + tipo + "-" + fmt(id) + " mudou de \"" + antigo + "\" para \"" + novo + "\".");
        }
        Auditoria.registar("CENTRAL_OPERACIONAL", tipo + "-" + fmt(id) + ": " + antigo + " -> " + novo);
    }

    private boolean pendente(String estado) {
        if (estado == null) return true;
        String e = estado.toLowerCase();
        return !(e.contains("resol") || e.contains("conclu") || e.contains("aprov")
                || e.contains("rejeit") || e.contains("cancel") || e.contains("atendido")
                || e.contains("ativo") || e.contains("arquiv") || e.contains("paga"));
    }

    private String prioridadeEstado(String estado) {
        return estado != null && estado.toLowerCase().contains("pendente") ? "Média" : "Baixa";
    }

    private String vazio(String valor, String padrao) {
        return valor == null || valor.isBlank() ? padrao : valor;
    }

    private int diasValidade(String tipo) {
        if (tipo == null) return 30;
        if (tipo.toLowerCase().contains("diário")) return 1;
        if (tipo.toLowerCase().contains("semanal")) return 7;
        return 30;
    }

    private int pesoPrioridade(String prioridade) {
        if ("Alta".equalsIgnoreCase(prioridade)) return 0;
        if ("Média".equalsIgnoreCase(prioridade)) return 1;
        return 2;
    }

    private String fmt(int id) {
        return String.format("%06d", id);
    }

    private void mostrarAviso(String mensagem) {
        Alert alerta = new Alert(Alert.AlertType.INFORMATION, mensagem, ButtonType.OK);
        alerta.setHeaderText(null);
        alerta.showAndWait();
    }

    private TableColumn<TarefaOperacional, String> coluna(String titulo, java.util.function.Function<TarefaOperacional, String> extrator) {
        TableColumn<TarefaOperacional, String> col = new TableColumn<>(titulo);
        col.setCellValueFactory(cell -> new javafx.beans.property.SimpleStringProperty(extrator.apply(cell.getValue())));
        return col;
    }

    public static class TarefaOperacional {
        private final String tipoRegisto;
        private final int id;
        private final String referencia;
        private final String tipo;
        private final String cidadao;
        private final String departamento;
        private final String prioridade;
        private final String estado;
        private final String prazo;
        private final String resumo;

        public TarefaOperacional(String tipoRegisto, int id, String referencia, String tipo, String cidadao,
                                 String departamento, String prioridade, String estado, String prazo, String resumo) {
            this.tipoRegisto = tipoRegisto;
            this.id = id;
            this.referencia = referencia;
            this.tipo = tipo;
            this.cidadao = cidadao;
            this.departamento = departamento;
            this.prioridade = prioridade;
            this.estado = estado;
            this.prazo = prazo;
            this.resumo = resumo;
        }

        public String getTipoRegisto() { return tipoRegisto; }
        public int getId() { return id; }
        public String getReferencia() { return referencia; }
        public String getTipo() { return tipo; }
        public String getCidadao() { return cidadao; }
        public String getDepartamento() { return departamento; }
        public String getPrioridade() { return prioridade; }
        public String getEstado() { return estado; }
        public String getPrazo() { return prazo; }
        public String getResumo() { return resumo; }
    }
}
