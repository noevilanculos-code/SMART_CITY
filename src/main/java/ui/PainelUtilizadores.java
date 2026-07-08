package ui;

import core.RepositorioFicheiro;
import javafx.collections.FXCollections;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import model.Perfil;
import model.Utilizador;

public class PainelUtilizadores extends PainelCRUD<Utilizador> {

    public PainelUtilizadores() {
        super(new RepositorioFicheiro<>("utilizadores.txt", Utilizador::paraLinha, Utilizador::fromLinha));
    }

    @Override
    protected String getTitulo() { return "Gestão de Utilizadores e Perfis"; }

    @Override
    protected void configurarColunas(TableView<Utilizador> tabela) {
        tabela.getColumns().setAll(java.util.List.of(
                coluna("ID", u -> String.valueOf(u.getId())),
                coluna("Nome", Utilizador::getNome),
                coluna("Utilizador", Utilizador::getUsername),
                coluna("Perfil", u -> u.getPerfil().toString()),
                coluna("Activo", u -> u.isActivo() ? "Sim" : "Não")
        ));
    }

    private TextField campoNome, campoUsername;
    private PasswordField campoSenha;
    private ComboBox<Perfil> comboPerfil;
    private CheckBox checkActivo;

    @Override
    protected GridPane construirFormulario(Utilizador existente) {
        GridPane grid = new GridPane();
        campoNome = new TextField(existente != null ? existente.getNome() : "");
        campoUsername = new TextField(existente != null ? existente.getUsername() : "");
        campoSenha = new PasswordField();
        comboPerfil = new ComboBox<>(FXCollections.observableArrayList(Perfil.values()));
        comboPerfil.setValue(existente != null ? existente.getPerfil() : Perfil.FUNCIONARIO);
        checkActivo = new CheckBox("Utilizador activo");
        checkActivo.setSelected(existente == null || existente.isActivo());

        grid.addRow(0, new Label("Nome completo:"), campoNome);
        grid.addRow(1, new Label("Nome de utilizador (login):"), campoUsername);
        grid.addRow(2, new Label(existente == null ? "Senha:" : "Nova senha (deixe vazio para manter):"), campoSenha);
        grid.addRow(3, new Label("Perfil (RBAC):"), comboPerfil);
        grid.addRow(4, new Label(""), checkActivo);
        return grid;
    }

    @Override
    protected Utilizador obterDoFormulario(Utilizador existente) {
        int id = existente != null ? existente.getId() : repositorio.proximoId(Utilizador::getId);
        String hash;
        if (!campoSenha.getText().isBlank()) {
            hash = Utilizador.gerarHash(campoSenha.getText());
        } else if (existente != null) {
            hash = existente.getSenhaHash();
        } else {
            throw new IllegalArgumentException("A senha é obrigatória para um novo utilizador.");
        }
        return new Utilizador(id, campoNome.getText(), campoUsername.getText(), hash, comboPerfil.getValue(), checkActivo.isSelected());
    }
}
