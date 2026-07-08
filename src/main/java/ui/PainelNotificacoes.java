package ui;

import core.RepositorioFicheiro;
import javafx.collections.FXCollections;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import model.Notificacao;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class PainelNotificacoes extends PainelCRUD<Notificacao> {

    private static final DateTimeFormatter FORMATO = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    public PainelNotificacoes() {
        super(new RepositorioFicheiro<>("notificacoes.txt", Notificacao::paraLinha, Notificacao::fromLinha));
    }

    @Override
    protected String getTitulo() { return "Notificações Internas"; }

    @Override
    protected void configurarColunas(TableView<Notificacao> tabela) {
        tabela.getColumns().setAll(java.util.List.of(
                coluna("ID", n -> String.valueOf(n.getId())),
                coluna("Destinatário", Notificacao::getDestinatarioPerfil),
                coluna("Mensagem", Notificacao::getMensagem),
                coluna("Data/Hora", Notificacao::getDataHora),
                coluna("Lida", n -> n.isLida() ? "Sim" : "Não")
        ));
    }

    private ComboBox<String> comboDestinatario;
    private TextField campoMensagem, campoDataHora;
    private CheckBox checkLida;

    @Override
    protected GridPane construirFormulario(Notificacao existente) {
        GridPane grid = new GridPane();
        comboDestinatario = new ComboBox<>(FXCollections.observableArrayList("TODOS", "ADMIN", "FUNCIONARIO"));
        comboDestinatario.setValue(existente != null ? existente.getDestinatarioPerfil() : "TODOS");
        campoMensagem = new TextField(existente != null ? existente.getMensagem() : "");
        campoDataHora = new TextField(existente != null ? existente.getDataHora() : LocalDateTime.now().format(FORMATO));
        checkLida = new CheckBox("Lida");
        checkLida.setSelected(existente != null && existente.isLida());

        grid.addRow(0, new Label("Destinatário:"), comboDestinatario);
        grid.addRow(1, new Label("Mensagem:"), campoMensagem);
        grid.addRow(2, new Label("Data/Hora:"), campoDataHora);
        grid.addRow(3, new Label(""), checkLida);
        return grid;
    }

    @Override
    protected Notificacao obterDoFormulario(Notificacao existente) {
        int id = existente != null ? existente.getId() : repositorio.proximoId(Notificacao::getId);
        return new Notificacao(id, comboDestinatario.getValue(), campoMensagem.getText(), campoDataHora.getText(), checkLida.isSelected());
    }
}
