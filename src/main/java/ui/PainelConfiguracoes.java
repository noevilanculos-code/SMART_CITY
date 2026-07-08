package ui;

import core.RepositorioFicheiro;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import model.Configuracao;

public class PainelConfiguracoes extends PainelCRUD<Configuracao> {

    public PainelConfiguracoes() {
        super(new RepositorioFicheiro<>("configuracoes.txt", Configuracao::paraLinha, Configuracao::fromLinha));
        garantirConfiguracoesBase();
        carregarDados();
    }

    private void garantirConfiguracoesBase() {
        if (repositorio.listarTodos().isEmpty()) {
            repositorio.adicionar(new Configuracao(1, "nome_municipio", "Beira"));
            repositorio.adicionar(new Configuracao(2, "provincia", "Sofala"));
            repositorio.adicionar(new Configuracao(3, "moeda", "MT"));
        }
    }

    @Override
    protected String getTitulo() { return "Configurações do Sistema"; }

    @Override
    protected void configurarColunas(TableView<Configuracao> tabela) {
        tabela.getColumns().setAll(java.util.List.of(
                coluna("ID", c -> String.valueOf(c.getId())),
                coluna("Chave", Configuracao::getChave),
                coluna("Valor", Configuracao::getValor)
        ));
    }

    private TextField campoChave, campoValor;

    @Override
    protected GridPane construirFormulario(Configuracao existente) {
        GridPane grid = new GridPane();
        campoChave = new TextField(existente != null ? existente.getChave() : "");
        campoValor = new TextField(existente != null ? existente.getValor() : "");
        grid.addRow(0, new Label("Chave (parâmetro):"), campoChave);
        grid.addRow(1, new Label("Valor:"), campoValor);
        return grid;
    }

    @Override
    protected Configuracao obterDoFormulario(Configuracao existente) {
        int id = existente != null ? existente.getId() : repositorio.proximoId(Configuracao::getId);
        return new Configuracao(id, campoChave.getText(), campoValor.getText());
    }
}
