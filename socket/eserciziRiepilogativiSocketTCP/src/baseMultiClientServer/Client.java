package baseMultiClientServer;

import java.io.*;
import java.net.Socket;

public class Client {

    private String ipServer = "localhost"; //Ip del server
    private int porta = 6789;//Porta su cui il server è in ascolto

    private Socket socket; //Rappresenta la connessione con il server

    private DataOutputStream versoServer; // Serve per inviare i messaggi al server
    private DataInputStream dalServer; // Serve per ricevere i messaggi dal server

    private BufferedReader tastiera; // Serve per leggere ciò che l'utente scrive da tatsiera

    private String messaggioServer; // Serve per memorizzare l'ultimo messaggio del server
    private String messaggioClient; // Serve per memorizzare l'ultimo messaggio del client


    /*
        Serve per collegare il client al server
            Crea il socket per stabilire la connessione con il server
            Prepara gli stream per leggere dalla tastiera, inviare al server e ricevere dal server
    * */
    public void connetti(){

        try {

            socket = new Socket(ipServer, porta);

            tastiera = new BufferedReader( new InputStreamReader(System.in) );

            versoServer = new DataOutputStream( socket.getOutputStream() );
            dalServer = new DataInputStream( socket.getInputStream() );

        } catch (IOException e) {
            throw new RuntimeException(e);
        }

    }


    /*
        Gestisce la comunicazione con il server
        Ripete: legge una riga da tastiera, la invia al server, legge la risposta e la stampa
        Si ferma quando l'utente scrive ESCI
        Infine chiude il socket
    * */
    public void comunica(){

        try {

            do {
                // Leggo il messaggio del client
                System.out.println("> ");
                messaggioClient = tastiera.readLine();

                // Invio al server il messaggio del client
                versoServer.writeBytes(messaggioClient + "\n");

                // Leggo la risposta del server
                messaggioServer = dalServer.readLine();
                System.out.println(messaggioServer);

            } while( !messaggioClient.equalsIgnoreCase("ESCI") );

            // Il client ha scritto ESCI, quindi chiudo la connessione con il server
            socket.close();

        } catch (IOException e) {
            throw new RuntimeException(e);
        }

    }

}
