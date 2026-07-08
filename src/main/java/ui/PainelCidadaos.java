package ui;

import core.RepositorioFicheiro;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import model.Cidadao;

public class PainelCidadaos extends PainelCRUD<Cidadao> {

    public PainelCidadaos() {
        super(new RepositorioFicheiro<>("cidadaos.txt", Cidadao::paraLinha, Cidadao::fromLinha));
    }

    @Override
    protected String getTitulo() { return "Cadastro de Cidadãos"; }

    @Override
    protected void configurarColunas(TableView<Cidadao> tabela) {
        tabela.getColumns().setAll(java.util.List.of(
                coluna("ID", c -> String.valueOf(c.getId())),
                coluna("Nome", Cidadao::getNome),
                coluna("NUIT", Cidadao::getNuit),
                coluna("BI", Cidadao::getBi),
                coluna("Telefone", Cidadao::getTelefone),
                coluna("Bairro", Cidadao::getBairro),
                coluna("Email", Cidadao::getEmail)
        ));
    }

    private TextField campoNome, campoNuit, campoBi, campoTelefone, campoBairro, campoEmail;

    @Override
    protected GridPane construirFormulario(Cidadao existente) {
        GridPane grid = new GridPane();
        campoNome = new TextField(existente != null ? existente.getNome() : "");
        campoNuit = new TextField(existente != null ? existente.getNuit() : "");
        campoBi = new TextField(existente != null ? existente.getBi() : "");
        campoTelefone = new TextField(existente != null ? existente.getTelefone() : "");
        campoBairro = new TextField(existente != null ? existente.getBairro() : "");
        campoEmail = new TextField(existente != null ? existente.getEmail() : "");

        grid.addRow(0, new Label("Nome:"), campoNome);
        grid.addRow(1, new Label("NUIT:"), campoNuit);
        grid.addRow(2, new Label("BI / Cartão de Cidadão:"), campoBi);
        grid.addRow(3, new Label("Telefone:"), campoTelefone);
        grid.addRow(4, new Label("Bairro:"), campoBairro);
        grid.addRow(5, new Label("Email:"), campoEmail);
        return grid;
    }

    @Override
    protected Cidadao obterDoFormulario(Cidadao existente) {
        int id = existente != null ? existente.getId() : repositorio.proximoId(Cidadao::getId);
        return new Cidadao(id, campoNome.getText(), campoNuit.getText(), campoBi.getText(),
                campoTelefone.getText(), campoBairro.getText(), campoEmail.getText());
    }
}
