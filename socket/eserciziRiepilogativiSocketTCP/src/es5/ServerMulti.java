package baseMultiClientServer;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

public class ServerMulti {

    private int porta; // Porta su cui il server si mette in ascolto
    private ServerSocket server; // Server per accettare i client che si connettono

    ServerMulti(int porta){
        this.porta = porta;
    }

    // Per ogni client che si connette viene creto un thread
    public void attendi(){

        try {

            // Il server si mette in scolto sulla porta
            server = new ServerSocket(porta);

            while( true ){
                // Il programma si ferma fino a quando un client non si connette
                Socket client = server.accept();

                Thread thread = new Thread( new ServerThread( client )); // Creo il serverthread
                thread.start(); // Faccio partire il thread
            }

        } catch (IOException e) {
            throw new RuntimeException(e);
        }

    }

}
