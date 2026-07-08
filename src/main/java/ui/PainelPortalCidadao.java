package ui;

import core.Auditoria;
import core.Sessao;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;

/** Portal do cidadão já autenticado: as suas reclamações, pedidos de licença, taxas e informação pública. */
public class PainelPortalCidadao {

    public PainelPortalCidadao(Stage palco, Runnable aoTerminarSessao) {
        BorderPane raiz = new BorderPane();

        Label boasVindas = new Label("Bem-vindo(a), " + Sessao.getInstancia().getUtilizadorActual().getNome() + " (Cidadão)");
        boasVindas.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: white;");

        Button botaoSair = new Button("Terminar Sessão");
        botaoSair.setStyle("-fx-background-color: #b00020; -fx-text-fill: white;");
        botaoSair.setOnAction(e -> {
            Auditoria.registar("LOGOUT_CIDADAO", "Fim de sessão de " + Sessao.getInstancia().getUtilizadorActual().getUsername());
            Sessao.getInstancia().terminarSessao();
            aoTerminarSessao.run();
        });

        HBox barraSuperior = new HBox(20, boasVindas, botaoSair);
        barraSuperior.setPadding(new Insets(10, 15, 10, 15));
        barraSuperior.setStyle("-fx-background-color: #1c3d5a;");
        HBox.setHgrow(boasVindas, javafx.scene.layout.Priority.ALWAYS);

        TabPane abas = new TabPane();
        abas.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);

        abas.getTabs().add(aba("Meus Casos", new PainelMeusCasos()));
        abas.getTabs().add(aba("Balcão Único", new PainelMeusRequerimentos()));
        abas.getTabs().add(aba("Carteira/Passe", new PainelCarteiraMunicipal()));
        abas.getTabs().add(aba("Minhas Reclamações", new PainelMinhasReclamacoes()));
        abas.getTabs().add(aba("Olho do Cidadão", new PainelMinhasDenuncias()));
        abas.getTabs().add(aba("Meus Pedidos de Licença", new PainelMeusPedidosLicenca()));
        abas.getTabs().add(aba("Minhas Taxas", new PainelMinhasTaxas()));
        abas.getTabs().add(aba("Balcão Vídeo", new PainelMeusAtendimentos()));
        abas.getTabs().add(aba("Apoio Social", new PainelMeuApoioSocial()));
        abas.getTabs().add(aba("Consultas Públicas", new PainelVotacaoCidadao()));
        abas.getTabs().add(aba("Avaliar Serviços", new PainelAvaliarServicos()));
        abas.getTabs().add(aba("Minhas Notificações", new PainelMinhasNotificacoes()));
        abas.getTabs().add(aba("Informação Pública", PainelInfoPublica.construir(false)));

        raiz.setTop(barraSuperior);
        raiz.setCenter(abas);

        palco.setScene(new Scene(raiz, 1050, 680));
        palco.setTitle("SmartCity — Portal do Cidadão");
        palco.show();
    }

    private Tab aba(String titulo, javafx.scene.Node conteudo) {
        Tab tab = new Tab(titulo);
        tab.setContent(conteudo);
        return tab;
    }
}
