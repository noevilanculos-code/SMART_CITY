package ui;

import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;

import java.text.NumberFormat;
import java.util.Locale;

public class PainelSimuladorImpacto extends BorderPane {

    private final TextField campoProjecto = new TextField("Nova escola municipal");
    private final TextField campoCustoInicial = new TextField("25000000");
    private final TextField campoCustoAnual = new TextField("1800000");
    private final TextField campoAnos = new TextField("10");
    private final TextField campoFamilias = new TextField("1200");
    private final TextField campoTransito = new TextField("8");
    private final TextField campoEmpregos = new TextField("45");
    private final Label resultado = new Label();

    public PainelSimuladorImpacto() {
        Label titulo = new Label("Simulador de Impacto Orçamental");
        titulo.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.addRow(0, new Label("Projecto:"), campoProjecto);
        grid.addRow(1, new Label("Custo inicial (MZN):"), campoCustoInicial);
        grid.addRow(2, new Label("Custo operacional anual (MZN):"), campoCustoAnual);
        grid.addRow(3, new Label("Horizonte (anos):"), campoAnos);
        grid.addRow(4, new Label("Famílias beneficiadas:"), campoFamilias);
        grid.addRow(5, new Label("Impacto no trânsito (%):"), campoTransito);
        grid.addRow(6, new Label("Empregos diretos estimados:"), campoEmpregos);

        Button botaoCalcular = new Button("Calcular Impacto");
        botaoCalcular.setOnAction(e -> calcular());

        resultado.setWrapText(true);
        resultado.setStyle("-fx-font-size: 14px;");

        VBox conteudo = new VBox(15, titulo, grid, botaoCalcular, resultado);
        conteudo.setPadding(new Insets(20));
        setCenter(conteudo);
        calcular();
    }

    private void calcular() {
        try {
            String projecto = campoProjecto.getText().isBlank() ? "Projecto municipal" : campoProjecto.getText();
            double custoInicial = Double.parseDouble(campoCustoInicial.getText());
            double custoAnual = Double.parseDouble(campoCustoAnual.getText());
            int anos = Integer.parseInt(campoAnos.getText());
            int familias = Integer.parseInt(campoFamilias.getText());
            double transito = Double.parseDouble(campoTransito.getText());
            int empregos = Integer.parseInt(campoEmpregos.getText());

            double custoTotal = custoInicial + (custoAnual * anos);
            double custoPorFamilia = familias == 0 ? 0 : custoTotal / familias;
            String leituraTransito = transito > 0
                    ? "aumenta pressão no trânsito em " + transito + "%"
                    : "reduz pressão no trânsito em " + Math.abs(transito) + "%";

            NumberFormat moeda = NumberFormat.getCurrencyInstance(new Locale("pt", "MZ"));
            resultado.setStyle("-fx-font-size: 14px; -fx-text-fill: #1f5132;");
            resultado.setText(projecto + "\n"
                    + "Custo acumulado em " + anos + " anos: " + moeda.format(custoTotal) + "\n"
                    + "Custo médio por família beneficiada: " + moeda.format(custoPorFamilia) + "\n"
                    + "Impacto urbano estimado: " + leituraTransito + "\n"
                    + "Emprego direto estimado: " + empregos + " postos\n"
                    + "Leitura executiva: priorizar se houver dotação orçamental e compensação de mobilidade.");
        } catch (NumberFormatException ex) {
            resultado.setStyle("-fx-font-size: 14px; -fx-text-fill: #b00020;");
            resultado.setText("Verifique os campos numéricos antes de calcular.");
        }
    }
}
