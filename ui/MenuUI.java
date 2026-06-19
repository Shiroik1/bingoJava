package ui;

import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class MenuUI extends VBox {
    public MenuUI(Stage stage){
        setSpacing(20);
        setAlignment(Pos.CENTER);

        Label title = new Label("Multiplayer BINGO Game");
        Button hostButton = new Button("HOST");
        Button joinButton = new Button("JOIN");

        //Host Button Logic
        hostButton.setOnAction(e -> {
            ui.HostUI hostUI = new HostUI(stage);
            stage.setScene(new Scene(hostUI, 500, 700));
        });

        //Join Button Logic
        joinButton.setOnAction(e -> {
            showJoinDialog(stage);
        });

        getChildren().addAll(title,hostButton,joinButton);
    }

    private void showJoinDialog(Stage stage){
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Join Lobby");

        Label nameLabel = new Label("Player Name");
        TextField nameField = new TextField();

        Label codeLabel = new Label("Lobby Code");
        TextField codeField = new TextField();

        VBox content = new VBox(10);

        content.getChildren().addAll(nameLabel,nameField,codeLabel,codeField);

        dialog.getDialogPane().setContent(content);

        ButtonType joinButtonType = new ButtonType("JOIN",ButtonBar.ButtonData.OK_DONE);

        dialog.getDialogPane().getButtonTypes().addAll(joinButtonType,ButtonType.CANCEL);

        dialog.showAndWait().ifPresent(response -> {
            if(response == joinButtonType){
                String playerName = nameField.getText().trim();
                String lobbyCode = codeField.getText().trim();

                if(playerName.isEmpty() || lobbyCode.isEmpty()){
                    showError("Please fill all fields.");
                    return;
                }

                ClientUI clientUI = new ClientUI(stage,playerName,lobbyCode);

                Scene scene = new Scene(clientUI, 500,700);

                stage.setScene(scene);
            }
        });
    }

    private void showError(String message){
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
