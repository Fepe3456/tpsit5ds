package multiClient;

import java.io.*;
import java.net.Socket;

public class ServerThread {

    private Socket client;
    private DataOutputStream versoClient;
    private DataInputStream dalClient;

    public ServerThread(Socket client) {
        this.client = client;
        try {
            /*stream di ingresso: dal client verso il server*/
            dalClient = new DataInputStream( client.getInputStream() );
            /*stream di uscita: dal server verso il client*/
            versoClient = new DataOutputStream(client.getOutputStream());
        } catch (IOException e) {
            System.err.println(e.getMessage());
        }
    }



}
