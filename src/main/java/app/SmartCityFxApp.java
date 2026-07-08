package app;

import javafx.application.Application;
import javafx.stage.Stage;
import ui.TelaInicial;

/**
 * Aplicação JavaFX real. O launcher SmartCityApp existe para facilitar execução em IDEs.
 */
public class SmartCityFxApp extends Application {

    @Override
    public void start(Stage palcoPrincipal) {
        new TelaInicial(palcoPrincipal);
    }

    public static void main(String[] args) {
        launch(args);
    }
}
