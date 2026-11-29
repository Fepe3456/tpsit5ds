package baseClientServer;

import java.io.BufferedReader;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

public class Server {

    // Rappresenta il socket del server
    // Si mette in ascolto e accetta le richieste di connessione dei client
    private ServerSocket server;

    private Socket client; //Rappresenta la connessione tra client - server

    private DataOutputStream versoClient; // Serve per inviare i messaggi al client
    private DataInputStream dalClient; // Serve per ricevere i messaggi dal client

    private String messaggioServer; // Serve per memorizzare l'ultimo messaggio del server
    private String messaggioClient; // Serve per memorizzare l'ultimo messaggio del client


    public void attendi(){

        try {

            // Avvio l'ascolto sulla porta 6789 del server
            System.out.println("Serve avviato ... ");
            server = new ServerSocket(6789);

            // Accetto la connessione del client
            client = server.accept();

            dalClient = new DataInputStream( client.getInputStream() );
            versoClient = new DataOutputStream( client.getOutputStream() );

        } catch (IOException e) {
            throw new RuntimeException(e);
        }

    }


    public void comunica(){

        try {

            do {
                // Leggo il messaggio del client
                messaggioClient = dalClient.readLine();

                // Elaboro il dato (in questo caso To Upper Case)
                messaggioServer = messaggioClient.toUpperCase();

                // Invio al client la risposta del server
                versoClient.writeBytes(messaggioServer + "\n");

            } while( !messaggioClient.equalsIgnoreCase("ESCI") );

            // Se voglio chiudere la connessione del server
            server.close();

        } catch (IOException e) {
            throw new RuntimeException(e);
        }

    }

}
