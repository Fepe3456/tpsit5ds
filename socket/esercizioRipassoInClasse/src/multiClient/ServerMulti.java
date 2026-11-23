package multiClient;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

public class ServerMulti {

    // Mi servono la porta e il ServerSocket
    private int porta;
    private ServerSocket serverSocket;

    ServerMulti(int porta){
        this.porta = porta;
    }


    public void attendi(){

        try {

            // Inizializzazione server socket
            serverSocket = new ServerSocket(porta);
            System.out.println(" Server partito sulla porta " + porta);

            while( true ){

                // Inizializzazione socket client
                Socket client = serverSocket.accept();

                Thread th = new Thread(new ServerThread(client));
                th.start();
            }

        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

}
