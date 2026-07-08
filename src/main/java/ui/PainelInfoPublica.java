package ui;

import core.RepositorioFicheiro;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import model.Notificacao;
import model.ObraPublica;
import model.RecolhaLixo;
import model.Transporte;

import java.util.List;
import java.util.function.Function;
import java.util.stream.Collectors;

/** Quadro de informação pública: recolha de lixo, avisos gerais e estado das obras. Apenas leitura. */
public class PainelInfoPublica {

    /** @param comBotaoActualizar se true, mostra um botão para recarregar os dados na hora. */
    public static VBox construir(boolean comBotaoActualizar) {
        VBox raiz = new VBox(20);
        raiz.setPadding(new Insets(15));

        Label titulo = new Label("Informação Pública Municipal");
        titulo.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");

        TableView<RecolhaLixo> tabelaLixo = new TableView<>();
        tabelaLixo.getColumns().setAll(List.of(
                coluna("Bairro", (RecolhaLixo r) -> r.getBairro()),
                coluna("Dia da Semana", (RecolhaLixo r) -> r.getDiaSemana()),
                coluna("Hora", (RecolhaLixo r) -> r.getHora()),
                coluna("Estado", (RecolhaLixo r) -> r.getEstado())
        ));
        tabelaLixo.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        tabelaLixo.setPrefHeight(180);
        tabelaLixo.setPlaceholder(new Label("Sem horários de recolha divulgados no momento."));

        TableView<Notificacao> tabelaAvisos = new TableView<>();
        tabelaAvisos.getColumns().setAll(List.of(
                coluna("Mensagem", (Notificacao n) -> n.getMensagem()),
                coluna("Data/Hora", (Notificacao n) -> n.getDataHora())
        ));
        tabelaAvisos.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        tabelaAvisos.setPrefHeight(180);
        tabelaAvisos.setPlaceholder(new Label("Sem avisos públicos no momento."));

        TableView<ObraPublica> tabelaObras = new TableView<>();
        tabelaObras.getColumns().setAll(List.of(
                coluna("Nome", (ObraPublica o) -> o.getNome()),
                coluna("Localização", (ObraPublica o) -> o.getLocalizacao()),
                coluna("Estado", (ObraPublica o) -> o.getEstado())
        ));
        tabelaObras.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        tabelaObras.setPrefHeight(180);
        tabelaObras.setPlaceholder(new Label("Sem obras públicas registadas no momento."));

        TableView<Transporte> tabelaTransporte = new TableView<>();
        tabelaTransporte.getColumns().setAll(List.of(
                coluna("Rota", (Transporte t) -> t.getRota()),
                coluna("Horário", (Transporte t) -> t.getHorarioPartida()),
                coluna("Motorista", (Transporte t) -> t.getMotorista()),
                coluna("Matrícula", (Transporte t) -> t.getMatricula()),
                coluna("Capacidade", (Transporte t) -> String.valueOf(t.getCapacidade()))
        ));
        tabelaTransporte.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        tabelaTransporte.setPrefHeight(180);
        tabelaTransporte.setPlaceholder(new Label("Sem rotas ou horários de transporte publicados."));

        Runnable carregar = () -> {
            RepositorioFicheiro<RecolhaLixo> repoLixo =
                    new RepositorioFicheiro<>("lixo.txt", RecolhaLixo::paraLinha, RecolhaLixo::fromLinha);
            tabelaLixo.setItems(FXCollections.observableArrayList(repoLixo.listarTodos()));

            RepositorioFicheiro<Notificacao> repoNotificacoes =
                    new RepositorioFicheiro<>("notificacoes.txt", Notificacao::paraLinha, Notificacao::fromLinha);
            List<Notificacao> publicas = repoNotificacoes.listarTodos().stream()
                    .filter(n -> "TODOS".equalsIgnoreCase(n.getDestinatarioPerfil()))
                    .collect(Collectors.toList());
            tabelaAvisos.setItems(FXCollections.observableArrayList(publicas));

            RepositorioFicheiro<ObraPublica> repoObras =
                    new RepositorioFicheiro<>("obras.txt", ObraPublica::paraLinha, ObraPublica::fromLinha);
            tabelaObras.setItems(FXCollections.observableArrayList(repoObras.listarTodos()));

            RepositorioFicheiro<Transporte> repoTransporte =
                    new RepositorioFicheiro<>("transporte.txt", Transporte::paraLinha, Transporte::fromLinha);
            if (repoTransporte.listarTodos().isEmpty()) {
                repoTransporte.adicionar(new Transporte(1, "Baixa - Munhava - Aeroporto", "António Mucavele", "BUS-101-MC", "06:00 / 12:00 / 17:30", 42));
                repoTransporte.adicionar(new Transporte(2, "Macúti - Ponta-Gêa - Baixa", "Carla Nhantumbo", "BUS-202-MC", "06:30 / 13:00 / 18:00", 36));
                repoTransporte.adicionar(new Transporte(3, "Manga - Chota - Universidade", "Edson Bila", "BUS-303-MC", "05:45 / 11:45 / 16:45", 50));
                repoTransporte.adicionar(new Transporte(4, "Esturro - Matacuane - Hospital Central", "Lúcia Sitoe", "BUS-404-MC", "07:00 / 14:00 / 19:00", 30));
            }
            tabelaTransporte.setItems(FXCollections.observableArrayList(repoTransporte.listarTodos()));
        };
        carregar.run();

        VBox blocoLixo = new VBox(5, new Label("Recolha de Lixo"), tabelaLixo);
        VBox blocoAvisos = new VBox(5, new Label("Avisos Gerais"), tabelaAvisos);
        VBox blocoObras = new VBox(5, new Label("Obras Públicas"), tabelaObras);
        VBox blocoTransporte = new VBox(5, new Label("Rotas e Horários de Transporte"), tabelaTransporte);

        if (comBotaoActualizar) {
            Button botaoActualizar = new Button("Actualizar Informação");
            botaoActualizar.setOnAction(e -> carregar.run());
            HBox rodape = new HBox(botaoActualizar);
            raiz.getChildren().addAll(titulo, blocoLixo, blocoTransporte, blocoAvisos, blocoObras, rodape);
        } else {
            raiz.getChildren().addAll(titulo, blocoLixo, blocoTransporte, blocoAvisos, blocoObras);
        }

        VBox.setVgrow(tabelaLixo, Priority.NEVER);
        return raiz;
    }

    private static <T> TableColumn<T, String> coluna(String titulo, Function<T, String> extrator) {
        TableColumn<T, String> col = new TableColumn<>(titulo);
        col.setCellValueFactory(cell -> new javafx.beans.property.SimpleStringProperty(extrator.apply(cell.getValue())));
        return col;
    }
}
