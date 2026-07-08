package ui;

import core.RepositorioFicheiro;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import model.Veiculo;

import java.util.List;
import java.util.Random;

/**
 * Gestão de Frota Municipal — MONITORIZAÇÃO GPS SIMULADA.
 * Não usa nenhum dispositivo de rastreamento real; as coordenadas de 10 veículos são
 * geradas/actualizadas artificialmente para imitar o comportamento de um painel de frota real.
 */
public class PainelFrota extends BorderPane {

    private final RepositorioFicheiro<Veiculo> repositorio =
            new RepositorioFicheiro<>("frota.txt", Veiculo::paraLinha, Veiculo::fromLinha);
    private final TableView<Veiculo> tabela = new TableView<>();
    private final Random aleatorio = new Random();

    // Coordenadas de referência: Beira, Sofala, Moçambique
    private static final double LAT_BASE = -19.8437;
    private static final double LON_BASE = 34.8389;

    public PainelFrota() {
        garantirFrotaBase();

        Label titulo = new Label("Gestão de Frota Municipal — GPS Simulado");
        titulo.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");
        Label aviso = new Label("⚠ As posições são simuladas para fins de demonstração (não há rastreamento GPS real).");
        aviso.setStyle("-fx-text-fill: #888; -fx-font-size: 11px;");

        tabela.getColumns().setAll(List.of(
                coluna("Matrícula", Veiculo::getMatricula),
                coluna("Tipo", Veiculo::getTipo),
                coluna("Motorista", Veiculo::getMotorista),
                coluna("Latitude", v -> String.format("%.5f", v.getLatitude())),
                coluna("Longitude", v -> String.format("%.5f", v.getLongitude())),
                coluna("Estado", Veiculo::getEstado)
        ));
        tabela.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        Button botaoSimular = new Button("Simular Movimento (actualizar GPS)");
        botaoSimular.setOnAction(e -> simularMovimento());
        Button botaoActualizar = new Button("Actualizar Lista");
        botaoActualizar.setOnAction(e -> carregar());

        VBox topo = new VBox(6, titulo, aviso);
        topo.setPadding(new Insets(15, 15, 0, 15));
        VBox rodape = new VBox(new javafx.scene.layout.HBox(10, botaoSimular, botaoActualizar));
        rodape.setPadding(new Insets(10));

        setTop(topo);
        setCenter(tabela);
        setBottom(rodape);
        BorderPane.setMargin(tabela, new Insets(10, 15, 0, 15));

        carregar();
    }

    private void garantirFrotaBase() {
        if (!repositorio.listarTodos().isEmpty()) return;
        String[][] seed = {
                {"AB-12-MC", "Camião de Lixo", "Jorge Macuácua"},
                {"AB-34-MC", "Camião de Lixo", "Fernando Sitoe"},
                {"AC-56-MC", "Ambulância", "Dra. Ilda Chissano"},
                {"AC-78-MC", "Ambulância", "Enf. Paulo Nhaca"},
                {"AD-11-MC", "Viatura Policial", "Agente Momade"},
                {"AD-22-MC", "Viatura Policial", "Agente Cuna"},
                {"AE-33-MC", "Camioneta de Manutenção", "Zeca Bila"},
                {"AE-44-MC", "Camioneta de Manutenção", "Armando Njale"},
                {"AF-55-MC", "Autocarro Municipal", "Alberto Come"},
                {"AF-66-MC", "Autocarro Municipal", "Suzana Marrengula"}
        };
        int id = 1;
        for (String[] linha : seed) {
            double lat = LAT_BASE + (aleatorio.nextDouble() - 0.5) * 0.05;
            double lon = LON_BASE + (aleatorio.nextDouble() - 0.5) * 0.05;
            repositorio.adicionar(new Veiculo(id++, linha[0], linha[1], linha[2], lat, lon, "Em Serviço"));
        }
    }

    private void carregar() {
        tabela.setItems(FXCollections.observableArrayList(repositorio.listarTodos()));
    }

    /** Simula o "GPS a mover-se": aplica um pequeno desvio aleatório à posição de cada veículo. */
    private void simularMovimento() {
        List<Veiculo> lista = repositorio.listarTodos();
        List<Veiculo> actualizados = lista.stream().map(v -> new Veiculo(
                v.getId(), v.getMatricula(), v.getTipo(), v.getMotorista(),
                v.getLatitude() + (aleatorio.nextDouble() - 0.5) * 0.01,
                v.getLongitude() + (aleatorio.nextDouble() - 0.5) * 0.01,
                v.getEstado()
        )).collect(java.util.stream.Collectors.toList());
        repositorio.guardarTodos(actualizados);
        carregar();
    }

    private TableColumn<Veiculo, String> coluna(String titulo, java.util.function.Function<Veiculo, String> extrator) {
        TableColumn<Veiculo, String> col = new TableColumn<>(titulo);
        col.setCellValueFactory(cell -> new javafx.beans.property.SimpleStringProperty(extrator.apply(cell.getValue())));
        return col;
    }
}
