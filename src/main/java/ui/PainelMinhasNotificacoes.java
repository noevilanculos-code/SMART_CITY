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
import javafx.scene.layout.VBox;
import model.Notificacao;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/** Portal do cidadão: notificações dirigidas a si (ex: mudanças de estado) + avisos gerais ("TODOS"). */
public class PainelMinhasNotificacoes extends BorderPane {

    private final RepositorioFicheiro<Notificacao> repositorio =
            new RepositorioFicheiro<>("notificacoes.txt", Notificacao::paraLinha, Notificacao::fromLinha);
    private final TableView<Notificacao> tabela = new TableView<>();
    private final String nomeCidadao;

    public PainelMinhasNotificacoes() {
        this.nomeCidadao = Sessao.getInstancia().getUtilizadorActual().getNome();

        Label titulo = new Label("Minhas Notificações");
        titulo.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");

        TableColumn<Notificacao, String> colMensagem = new TableColumn<>("Mensagem");
        colMensagem.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getMensagem()));
        colMensagem.setPrefWidth(500);
        TableColumn<Notificacao, String> colData = new TableColumn<>("Data/Hora");
        colData.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getDataHora()));

        tabela.getColumns().setAll(List.of(colMensagem, colData));
        tabela.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        tabela.setPlaceholder(new Label("Sem notificações no momento."));

        Button botaoActualizar = new Button("Actualizar");
        botaoActualizar.setOnAction(e -> carregar());

        VBox topo = new VBox(10, titulo);
        topo.setPadding(new Insets(15, 15, 0, 15));
        VBox rodape = new VBox(botaoActualizar);
        rodape.setPadding(new Insets(10));

        setTop(topo);
        setCenter(tabela);
        setBottom(rodape);
        BorderPane.setMargin(tabela, new Insets(10, 15, 0, 15));

        carregar();
    }

    private void carregar() {
        List<Notificacao> minhas = repositorio.listarTodos().stream()
                .filter(n -> n.getDestinatarioPerfil().equalsIgnoreCase(nomeCidadao)
                        || n.getDestinatarioPerfil().equalsIgnoreCase("TODOS"))
                .sorted(Comparator.comparing(Notificacao::getId).reversed())
                .collect(Collectors.toList());
        tabela.setItems(FXCollections.observableArrayList(minhas));
    }
}
