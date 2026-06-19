package network;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

public class ClientConnection {
    private Socket socket;
    private PrintWriter writer;
    private BufferedReader reader;

    public interface messageListener{
        void onMessageReceived(String message);
    }

    public void connectToServer(String host, messageListener listener){
        try{
            socket = new Socket(host, 5000);

            writer = new PrintWriter(socket.getOutputStream(), true);

            reader = new BufferedReader(new InputStreamReader(socket.getInputStream()));

            System.out.println("Connected!!");

            new Thread(() -> {
                try{
                    while(true){
                        String message = reader.readLine();

                        if(message == null){
                            break;
                        }

                        listener.onMessageReceived(message);
                    }
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }).start();
        }
        catch (IOException e){
            e.printStackTrace();
        }
    }

    public void disconnect(){
        try{
            if(socket != null){
                socket.close();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void sendMessage(String message){
        writer.println(message);
    }
}
