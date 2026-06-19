package ui;

import javafx.animation.KeyFrame;
import javafx.animation.ScaleTransition;
import javafx.animation.SequentialTransition;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import javafx.util.Duration;
import model.BingoCard;
import model.GameState;
import network.ClientConnection;
import network.LobbyCodeGenerator;
import network.MessageType;

public class ClientUI extends BorderPane {

    private static final String NORMAL_STYLE =
            """
            -fx-font-size: 16px;
            -fx-font-weight: bold;
            -fx-background-radius: 15;
            -fx-border-radius: 15;
            -fx-background-color: white;
            -fx-text-fill: black;
            -fx-border-color: #e9ffe0;
            -fx-border-width: 2;
            """;

    private static final String HOVER_STYLE =
            """
            -fx-font-size: 16px;
            -fx-font-weight: bold;
            -fx-background-radius: 15;
            -fx-border-radius: 15;
            -fx-background-color: #44cc66;
            -fx-text-fill: white;
            -fx-border-color: #7dff9a;
            -fx-border-width: 2;
            """;

    private static final String MARKED_STYLE =
            """
            -fx-font-size: 16px;
            -fx-font-weight: bold;
            -fx-background-radius: 15;
            -fx-border-radius: 15;
            -fx-background-color: #44cc66;
            -fx-text-fill: white;
            -fx-border-color: #7dff9a;
            -fx-border-width: 2;
            """;

    private static final String DISABLED_STYLE =
            """
            -fx-font-size: 16px;
            -fx-font-weight: bold;
            -fx-background-radius: 15;
            -fx-border-radius: 15;
            -fx-background-color: white;
            -fx-text-fill: black;
            -fx-border-color: #e9ffe0;
            -fx-border-width: 2;
            """;

    private final Stage stage;
    private final String playerName;
    private final String lobbyCode;

    private ClientConnection connection;

    private boolean ready = false;
    private boolean canClick = false;
    private boolean gameEnded = false;

    private Label numberLabel;

    private GridPane boardGrid;

    private ListView<String> playerListView;

    private Button readyButton;
    private Button leaveButton;

    private BingoCard card;

    private ProgressBar timerBar;
    private Timeline timerTimeline;
    private final double TURN_TIME = 10.0;
    private double remainingTime;

    private GameState currentState = GameState.CLIENT_LOBBY;

    private int currentNum = -1;

    public ClientUI(Stage stage, String playerName, String lobbyCode){

        this.stage = stage;
        this.playerName = playerName;
        this.lobbyCode = lobbyCode;

        setupUI();
        connectToServer();

    }

    private void setupUI(){
        setPadding(new Insets(20));

        VBox root = new VBox(20);

        root.setAlignment(Pos.CENTER);

        numberLabel = new Label("Current Number: NONE");
        numberLabel.setStyle(
                "-fx-text-fill: white;" +
                        "-fx-font-size: 22;"
        );

        timerBar = new ProgressBar(1);
        timerBar.setPrefWidth(400);
        timerBar.setStyle("-fx-accent = #4CAF50;");

        boardGrid = new GridPane();
        boardGrid.setHgap(5);
        boardGrid.setVgap(5);
        boardGrid.setAlignment(Pos.CENTER);
        generateBoard();

        StackPane boardWrapper = new StackPane(boardGrid);
        boardWrapper.setAlignment(Pos.CENTER);

        VBox.setVgrow(boardWrapper, Priority.ALWAYS);

        playerListView = new ListView<>();
        playerListView.setPrefWidth(200);
        playerListView.setPrefHeight(150);

        readyButton = new Button("READY");
        leaveButton = new Button("LEAVE");
        readyButton.prefWidth(150);
        leaveButton.prefWidth(150);

        readyButton.setOnAction(e -> {
            ready = !ready;
            connection.sendMessage(MessageType.READY + ":" + playerName + ":" + ready);
            readyButton.setDisable(true);
        });

        leaveButton.setOnAction(e -> {
            connection.sendMessage(MessageType.LEAVE + ":" + playerName);
            connection.disconnect();
            MenuUI menuUI = new MenuUI(stage);

            stage.getScene().setRoot(menuUI);
        });

        HBox buttonBox = new HBox(15, readyButton, leaveButton);
        buttonBox.setAlignment(Pos.CENTER);

        root.getChildren().addAll(numberLabel,timerBar,boardWrapper,playerListView,buttonBox);
        setCenter(root);
        setStyle(
                "-fx-background-color: #1E1E1E;" +
                        "-fx-padding: 20;"
        );
    }

    private void connectToServer(){
        String hostIP = LobbyCodeGenerator.decodeCode(lobbyCode);
        if(hostIP == null){
            showError("Invalid lobby code");
            return;
        }

        connection = new ClientConnection();
        connection.connectToServer(hostIP, message -> Platform.runLater(() -> {
            handleMessage(message);
        }));
        connection.sendMessage(MessageType.PLAYER + ":" + playerName);
    }

    private void handleMessage(String message){
        String[] parts = message.split(":");
        String type = parts[0];

        switch (type){
            case MessageType.NUMBER -> {
                currentNum = Integer.parseInt(parts[1]);
                canClick = true;
                numberLabel.setText("BINGO Number: " + currentNum);
                startTurnTimer();
                refreshBoardStyles();
            }
            case MessageType.PLAYER_LIST -> {
                updatePlayerList(parts);
            }
            case MessageType.WINNER -> {
                showWinner(parts[1]);
            }
            case MessageType.RESET_GAME -> resetGame();
        }
    }

    private void updatePlayerList(String[] parts){
        playerListView.getItems().clear();

        for(int i = 1; i < parts.length; i++){
            String[] playerData = parts[i].split(",");

            String name = playerData[0];

            boolean ready = Boolean.parseBoolean(playerData[1]);

            String status = ready ? "READY" : "NOT READY";

            playerListView.getItems().add(name + " - " + status);
        }

    }

    public void generateBoard() {

        card = new BingoCard(5);

        int[][] board = card.getBoard();

        boardGrid.getChildren().clear();

        for (int row = 0; row < 5; row++) {
            for (int col = 0; col < 5; col++) {

                int number = board[row][col];

                Button cell;

                if (row == 2 && col == 2) {
                    cell = new Button("FREE");
                    cell.setUserData(true);
                    cell.setStyle(MARKED_STYLE);
                }
                else {
                    cell = new Button(String.valueOf(number));
                    cell.setUserData(false);
                    cell.setStyle(NORMAL_STYLE);
                }

                cell.setPrefSize(60, 60);
                int finalRow = row;
                int finalCol = col;

                cell.setOnMouseEntered(e -> {
                    boolean marked = (boolean) cell.getUserData();
                    if(canClick && !marked){
                        cell.setStyle(HOVER_STYLE);
                        cell.setScaleX(1.08);
                        cell.setScaleY(1.08);
                    }
                });

                cell.setOnMouseExited(e -> {
                    cell.setScaleX(1);
                    cell.setScaleY(1);
                    updateCellStyle(cell);
                });

                cell.setOnAction(e -> {
                    if(!canClick){
                        return;
                    }

                    boolean marked = (boolean) cell.getUserData();

                    if(marked){
                        return;
                    }

                    if(number != currentNum){
                        return;
                    }

                    animateClick(cell);
                    cell.setUserData(true);
                    card.markCell(finalRow, finalCol);
                    updateCellStyle(cell);
                    if (card.hasBingo()) {
                        connection.sendMessage(MessageType.BINGO + ":" + playerName);
                        System.out.println("SENDDING BINGO");
                    }
                });

                boardGrid.add(cell, col, row);

            }
        }
    }

    private void showError(String message){
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void showWinner(String winnerName){

        if(gameEnded){
            return;
        }

        gameEnded = true;
        canClick = false;
        refreshBoardStyles();

        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("BINGO!!");
        alert.setHeaderText(winnerName + " wins!");
        alert.setContentText("Wanna play again?");

        ButtonType playAgain = new ButtonType("Play Again");
        ButtonType leave = new ButtonType("Leave");

        alert.getButtonTypes().setAll(playAgain, leave);

        alert.showAndWait().ifPresent(result -> {
            if(result == playAgain){
                connection.sendMessage(MessageType.PLAY_AGAIN + ":" + playerName);
            }
            else{
                connection.sendMessage(MessageType.LEAVE + ":" + playerName);
                stage.getScene().setRoot(new MenuUI(stage));
            }
        });
    }

    private void animateClick(Button button){
        ScaleTransition shrink = new ScaleTransition(Duration.millis(80),button);
        shrink.setToX(0.9);
        shrink.setToY(0.9);
        ScaleTransition grow = new ScaleTransition(Duration.millis(80),button);
        grow.setToX(1);
        grow.setToY(1);
        SequentialTransition animation = new SequentialTransition(shrink, grow);
        animation.play();
    }

    private void startTurnTimer(){
        remainingTime = TURN_TIME;
        timerBar.setProgress(1);
        if(timerTimeline != null){
            timerTimeline.stop();
        }
        timerTimeline = new Timeline(new KeyFrame(Duration.millis(16), e -> {
            remainingTime -= 0.016;
            double progress = remainingTime / TURN_TIME;
            timerBar.setProgress(Math.max(progress, 0));

            if(progress < 0.3){
                timerBar.setStyle("-fx-accent: red");
            }
            else{
                timerBar.setStyle("-fx-accent: #4CAF50;");
            }

            if(remainingTime <= 0){
                canClick = false;
                refreshBoardStyles();
                timerTimeline.stop();
            }
        }));
        timerTimeline.setCycleCount(Timeline.INDEFINITE);
        timerTimeline.play();
    }

    public void updateCellStyle(Button cell){
        boolean marked = (boolean) cell.getUserData();
        if(marked){
            cell.setStyle(MARKED_STYLE);
            return;
        }

        if(!canClick){
            cell.setStyle(DISABLED_STYLE);
        }
        else {
            cell.setStyle(NORMAL_STYLE);
        }
    }

    private void refreshBoardStyles(){
        for(Node node : boardGrid.getChildren()){
            if(node instanceof Button cell){
                updateCellStyle(cell);
            }
        }
    }

    private void resetGame(){
        gameEnded = false;
        canClick = false;
        currentNum = -1;
        numberLabel.setText("Waiting for game...");
        ready = false;
        readyButton.setText("READY");
        timerBar.setProgress(1);
        generateBoard();
        refreshBoardStyles();
    }

    }

