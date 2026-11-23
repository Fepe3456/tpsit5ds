package es1_rivisto;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

public class Server {

    // Serve il socket client
    private Socket client;
    //Serve il SocketClient --> serve per accettare le connessioni del client
    private ServerSocket serverSocket;

    private DataInputStream dalClient;
    private DataOutputStream versoClient;


    public void attendi(){
        try {

            // Inizializzazione server socket
            serverSocket = new ServerSocket(6789);

            // Accettiamo la connessione del client --> .accept()
            client = serverSocket.accept();

            dalClient = new DataInputStream( client.getInputStream() );
            versoClient = new DataOutputStream( client.getOutputStream() );

        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }


    public void comunica(){

        try{

            // Leggo il messaggio dle client
            String messaggio = dalClient.readLine();
            //Leggere i numeri dividendo la stringa
            String[] numeri = messaggio.split(",");

            while ( !messaggio.equalsIgnoreCase("ESCI") ){

                int somma = 0;
                for (int i = 0; i < numeri.length; i++) {
                    // Trasformarlo in int da String
                    // Classe wrapper
                    // esempi classi_wrapper - classi_primitive --> Integer - int    Character - char     Float - float
                    somma += Integer.parseInt(numeri[i]);
                }
                float media = somma / numeri.length;
                System.out.println("Media: " + media);

                // Invio il risultato (media) al client
                versoClient.writeBytes("Media: " + media + "\n");

                messaggio = dalClient.readLine();
                numeri = messaggio.split(",");

            }

        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

}
