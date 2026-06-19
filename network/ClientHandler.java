package network;

import model.Player;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

public class ClientHandler implements Runnable {
    private final Socket socket;
    private final HostServer server;

    private BufferedReader reader;
    private PrintWriter writer;
    private String lobbyCode;
    private Player player;

    private boolean running = true;

    public ClientHandler(Socket socket, HostServer server){
        this.socket = socket;
        this.server = server;
        try{
            reader = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            writer = new PrintWriter(socket.getOutputStream(), true);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void run() {
        String message;

        try{
            while(running && (message = reader.readLine()) != null) {
                handleMessage(message);
            }
        }
        catch (IOException e){
            e.printStackTrace();
        }
        finally {
            disconnect();
        }
    }

    private void handleMessage(String message){
        String[] parts = message.split(":", 4);

        String type = parts[0];

        String name = parts.length > 1 ? parts[1] : "";

        String payload = parts.length > 2 ? parts[2] : "";

        switch (type){
            case MessageType.PLAYER -> handlePlayer(name);
            case MessageType.READY -> handleReady(payload);
            case MessageType.LEAVE -> handleLeave();
            case MessageType.BINGO -> handleBingo();
            case MessageType.PLAY_AGAIN -> {
                server.playerPlayAgain(parts[1]);
            }
            default -> System.out.println("Unknown message: " + message);
        }
    }

    private void handlePlayer(String name){
        player = new Player(name);
        server.addPlayer(player, this);
    }

    private void handleReady(String payload){
        if(player == null) return;

        boolean isReady = Boolean.parseBoolean(payload);

        player.setReady(isReady);

        server.broadcastPlayerList();
    }

    private void handleLeave(){
        if(player != null){
            server.removePlayer(player);
        }
        disconnect();
    }

    private void handleBingo(){
        if(player == null){
            return;
        }
        server.playerWon(player.getName());
    }

    public void sendMessage(String message){
        if(writer != null){
            writer.println(message);
        }
    }

    public void disconnect(){
        running = false;
        try{
            if(socket != null && !socket.isClosed()){
                socket.close();
            }
        }
        catch (IOException e){
            e.printStackTrace();
        }

        if(player != null){
            server.removePlayer(player);
        }
    }
}
