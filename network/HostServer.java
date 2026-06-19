package network;

import javafx.application.Platform;
import model.Player;
import ui.HostUI;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.*;

public class HostServer {

    private int playAgainVotes = 0;

    private ServerSocket serverSocket;

    private List<ClientHandler> clients = new ArrayList<>();
    private List<Player> players = new ArrayList<>();
    private Set<Integer> drawnNumbers = new HashSet<>();

    private String lobbyCode;

    private HostUI hostUI;

    public HostServer(String lobbyCode, HostUI hostUI){
        this.lobbyCode = lobbyCode;
        this.hostUI = hostUI;
    }

    public void startServer(){
        new Thread(() -> {
            try{
                serverSocket = new ServerSocket(5000);
                while(true){
                    Socket socket = serverSocket.accept();
                    ClientHandler client = new ClientHandler(socket, this);
                    clients.add(client);
                    new Thread(client).start();
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }).start();
    }

    public void stopServer(){
        try{
            if(serverSocket != null){
                serverSocket.close();
            }
        }
        catch (IOException e){
            e.printStackTrace();
        }
    }

    public void addPlayer(Player player, ClientHandler handler){
        players.add(player);
        clients.add(handler);
        broadcastPlayerList();
    }

    public void removePlayer(Player player){
        players.remove(player);
        broadcastPlayerList();
    }

    public void playerPlayAgain(String playerName){
        playAgainVotes++;
        if(playAgainVotes >= players.size()){
            resetLobby();
        }
    }

    private void resetLobby(){
        playAgainVotes = 0;
        drawnNumbers.clear();
        for(Player player: players){
            player.setReady(false);
        }
        broadcast(MessageType.RESET_GAME);
        broadcastPlayerList();
        if(hostUI != null){
            Platform.runLater(() -> {
                hostUI.resetHostUI();
            });
        }
    }

    public void broadcastPlayerList(){
        StringBuilder builder = new StringBuilder();

        builder.append(MessageType.PLAYER_LIST);

        for(Player player: players){
            builder.append(":").append(player.getName()).append(",").append(player.isReady());
        }

        broadcast(builder.toString());

        if(hostUI != null){
            Platform.runLater(() -> {
                hostUI.refreshStartButton();
            });
        }

    }

    public void broadcast(String message){
        for(ClientHandler client: clients){
            client.sendMessage(message);
        }
    }

    public boolean areAllPlayersReady(){
        if(players.isEmpty()){
            return false;
        }

        for(Player player: players){
            if(!player.isReady()){
                return false;
            }
        }

        return true;

    }

    public int generateUniqueNumber(){
        Random random = new Random();

        int number;

        do{
            number = random.nextInt(75) + 1;
        }
        while(drawnNumbers.contains(number));

        drawnNumbers.add(number);
        return number;
    }

    public void playerWon(String playerName){
        broadcast(MessageType.WINNER + ":" + playerName);
    }

    public void setHostUI(HostUI hostUI){
        this.hostUI = hostUI;
    }

}
