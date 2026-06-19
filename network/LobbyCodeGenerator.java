package network;

import java.net.InetAddress;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Random;

public class LobbyCodeGenerator {

    /*This is a simple encoding algorithm that fetch the device's IPv4 address
    * and encode it to a Base64 String*/
    public static String generateCode(){
        try{
            String ip = InetAddress.getLocalHost().getHostAddress();

            return Base64.getUrlEncoder().withoutPadding().encodeToString(ip.getBytes(StandardCharsets.UTF_8));
        }
        catch (Exception e){
            e.printStackTrace();
            return null;
        }
    }

    /*This function decodes the Base64 code recieves as a String back to IPv4 address*/
    public static String decodeCode(String code){
        try{
            byte[] decoded = Base64.getUrlDecoder().decode(code);
            return new String(decoded, StandardCharsets.UTF_8);
        }
        catch (Exception e){
            e.printStackTrace();
            return null;
        }
    }
}
