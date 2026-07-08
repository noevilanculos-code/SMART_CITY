package ui;

import core.Auditoria;
import core.Sessao;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;

public class MainView {

    public MainView(Stage palco, Runnable aoTerminarSessao) {
        BorderPane raiz = new BorderPane();

        Label boasVindas = new Label("Bem-vindo(a), " + Sessao.getInstancia().getUtilizadorActual().getNome()
                + "  (" + Sessao.getInstancia().getUtilizadorActual().getPerfil() + ")");
        boasVindas.setStyle("-fx-font-size: 14px; -fx-font-weight: bold;");

        Button botaoSair = new Button("Terminar Sessão");
        botaoSair.setOnAction(e -> {
            Auditoria.registar("LOGOUT", "Fim de sessão de " + Sessao.getInstancia().getUtilizadorActual().getUsername());
            Sessao.getInstancia().terminarSessao();
            aoTerminarSessao.run();
        });

        HBox barraSuperior = new HBox(20, boasVindas, botaoSair);
        barraSuperior.setPadding(new Insets(10, 15, 10, 15));
        barraSuperior.setStyle("-fx-background-color: #1c3d5a;");
        boasVindas.setStyle(boasVindas.getStyle() + " -fx-text-fill: white;");
        botaoSair.setStyle("-fx-background-color: #b00020; -fx-text-fill: white;");
        HBox.setHgrow(boasVindas, javafx.scene.layout.Priority.ALWAYS);

        TabPane abas = new TabPane();
        abas.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);

        abas.getTabs().add(aba("Dashboard", new PainelDashboard()));
        abas.getTabs().add(aba("Pesquisa Global", new PainelPesquisaGlobal()));
        abas.getTabs().add(aba("Central Operacional", new PainelCentralOperacional()));
        abas.getTabs().add(aba("Cidadãos", new PainelCidadaos()));
        abas.getTabs().add(aba("Licenciamento", new PainelLicencas()));
        abas.getTabs().add(aba("Requerimentos", new PainelRequerimentosMunicipais()));
        abas.getTabs().add(aba("Reclamações", new PainelReclamacoes()));
        abas.getTabs().add(aba("Denúncias/Fiscalização", new PainelDenunciasFiscalizacao()));
        abas.getTabs().add(aba("Ordens de Trabalho", new PainelOrdensTrabalho()));
        abas.getTabs().add(aba("Balcão Vídeo", new PainelAtendimentosVideo()));
        abas.getTabs().add(aba("Apoio Social", new PainelApoioSocial()));
        abas.getTabs().add(aba("Obras Públicas", new PainelObras()));
        abas.getTabs().add(aba("Recolha de Lixo", new PainelLixo()));
        abas.getTabs().add(aba("Iluminação", new PainelIluminacao()));
        abas.getTabs().add(aba("Transporte", new PainelTransporte()));
        abas.getTabs().add(aba("Emergências", new PainelEmergencias()));
        abas.getTabs().add(aba("Taxas e Pagamentos", new PainelTaxas()));
        abas.getTabs().add(aba("Passes/Carteira", new PainelPassesTransporte()));
        abas.getTabs().add(aba("Frota Municipal (GPS simulado)", new PainelFrota()));
        abas.getTabs().add(aba("Consultas Públicas", new PainelConsultasPublicas()));
        abas.getTabs().add(aba("Produtividade", new PainelProdutividade()));
        abas.getTabs().add(aba("Simulador Orçamental", new PainelSimuladorImpacto()));
        abas.getTabs().add(aba("Relatórios", new PainelRelatoriosExportacao()));
        abas.getTabs().add(aba("Notificações", new PainelNotificacoes()));

        if (Sessao.getInstancia().isAdmin()) {
            abas.getTabs().add(aba("Centro Executivo", new PainelCentroComandoExecutivo()));
            abas.getTabs().add(aba("Transparência/SLA", new PainelTransparenciaRelatorio()));
            abas.getTabs().add(aba("Utilizadores", new PainelUtilizadores()));
            abas.getTabs().add(aba("Auditoria", new PainelAuditoria()));
            abas.getTabs().add(aba("Configurações", new PainelConfiguracoes()));
        }

        raiz.setTop(barraSuperior);
        raiz.setCenter(abas);

        palco.setScene(new Scene(raiz, 1150, 700));
        palco.setTitle("SmartCity — Sistema Inteligente de Gestão Municipal");
        palco.show();
    }

    private Tab aba(String titulo, javafx.scene.Node conteudo) {
        Tab tab = new Tab(titulo);
        tab.setContent(conteudo);
        return tab;
    }
}
