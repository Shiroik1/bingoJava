package ui;

import javafx.animation.PauseTransition;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.input.Clipboard;
import javafx.scene.input.ClipboardContent;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.util.Duration;
import model.GameState;
import network.HostServer;
import network.LobbyCodeGenerator;
import network.MessageType;

public class HostUI extends VBox {
    private HostServer server;

    private GameState currentState = GameState.HOST_LOBBY;

    private VBox playerListBox;

    private Label numberLabel;

    private Button toggleServerButton;
    private Button startGameButton;
    private Button generateButton;

    private boolean serverRunning = false;
    private boolean gameRunning = false;

    private String lobbyCode;

    public HostUI(Stage stage){
        setSpacing(20);
        setAlignment(Pos.CENTER);

        setStyle("-fx-background-color: #1E1E1E;" +
                "-fx-padding: 20;");

        Label title = new Label("HOST LOBBY");

        title.setStyle("-fx-text-fill: white;" +
                "-fx-font-size: 28;" +
                "-fx-font-weight: bold;");

        TextField lobbyCodeField = new TextField();
        lobbyCodeField.setEditable(false);
        lobbyCodeField.setPrefWidth(250);

        Button copyButton = new Button("COPY");

        numberLabel = new Label("Current Number: NONE");
        numberLabel.setStyle(
                "-fx-text-fill: white;" +
                        "-fx-font-size: 22;"
        );

        playerListBox = new VBox(10);
        playerListBox.setAlignment(Pos.CENTER);

        toggleServerButton = new Button("START SERVER");
        startGameButton = new Button("START GAME");
        generateButton = new Button("DRAW NUMBER");

        startGameButton.setDisable(true);
        generateButton.setDisable(true);

        copyButton.setOnAction(e -> {
            Clipboard clipboard = Clipboard.getSystemClipboard();
            ClipboardContent content = new ClipboardContent();
            content.putString(lobbyCodeField.getText());
            clipboard.setContent(content);
        });

        toggleServerButton.setOnAction(e -> {
            if(!serverRunning){
                startServer();
                lobbyCodeField.setText(lobbyCode);
            }
            else{
                stopServer();
                lobbyCodeField.setText("SERVER OFFLINE");
            }
        });

        startGameButton.setOnAction(e -> {
            if(!server.areAllPlayersReady()){
                return;
            }
            currentState = GameState.IN_GAME;
            gameRunning = true;
            startGameButton.setDisable(true);
            generateButton.setDisable(false);
            server.broadcast(MessageType.START_GAME + ":START");
            generateNumber();
        });

        generateButton.setOnAction(e -> {
            if(!gameRunning){
                return;
            }
            generateNumber();
        });

        getChildren().addAll(title,lobbyCodeField,copyButton,numberLabel,toggleServerButton,startGameButton,generateButton,playerListBox);

    }

    private void startServer(){
        lobbyCode = LobbyCodeGenerator.generateCode();
        server = new HostServer(lobbyCode,this);
        server.setHostUI(this);

        server.startServer();

        serverRunning = true;
        gameRunning = true;

        toggleServerButton.setText("STOP SERVER");
    }

    private void stopServer(){
        server.stopServer();

        serverRunning = false;

        gameRunning = false;

        currentState = GameState.HOST_LOBBY;

        toggleServerButton.setText("START SERVER");
        numberLabel.setText("Current Number: NONE");

        playerListBox.getChildren().clear();

        startGameButton.setDisable(true);
        generateButton.setDisable(true);
    }

    public void updatePlayerList(String[] players){
        playerListBox.getChildren().clear();

        for(String playerData: players){
            if(playerData.isEmpty()){
                continue;
            }

            String[] data = playerData.split(",");
            String name = data[0];

            boolean ready = Boolean.parseBoolean(data[1]);

            Label label = new Label(name + (ready ? " READY" : " NOT READY"));
            label.setStyle(
                    "-fx-text-fill: white;" +
                            "-fx-font-size: 16;"
            );

            playerListBox.getChildren().add(label);
        }

        if(server != null && server.areAllPlayersReady() && !gameRunning){
            startGameButton.setDisable(false);
        }
    }

    private void generateNumber(){
        generateButton.setDisable(true);
        generateButton.setText("Wait a sec...");

        int number = server.generateUniqueNumber();

        numberLabel.setText("Current Number: " + number);

        server.broadcast(MessageType.NUMBER + ":" + number);

        PauseTransition cooldown = new PauseTransition(Duration.seconds(3));

        cooldown.setOnFinished(e -> {
            generateButton.setDisable(false);
            generateButton.setText("DRAW NUMBER");
        });

        cooldown.play();
    }

    public void refreshStartButton(){
        boolean enable = server.areAllPlayersReady();
        startGameButton.setDisable(!enable);
    }

    public void resetHostUI(){
        startGameButton.setDisable(true);
        generateButton.setDisable(true);
        numberLabel.setText("Waiting...");
    }

}
