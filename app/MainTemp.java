package app;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;
import ui.MenuUI;

public class MainTemp extends Application {
    static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage stage) throws Exception {

        MenuUI menuUI = new MenuUI(stage);

        Scene scene = new Scene(menuUI,500,500);

        stage.setScene(scene);
        stage.setTitle("BINGO Game");
        stage.show();
    }
}
