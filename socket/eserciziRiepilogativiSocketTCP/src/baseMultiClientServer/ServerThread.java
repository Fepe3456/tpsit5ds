package baseMultiClientServer;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.Socket;

public class ServerThread implements  Runnable {

    // Creo un contatore condiviso tra tutte le istanze di ServerThread per sapere quanti client sono connessi al server
    private static int clientConnessi = 0;

    private Socket client; // Socket associato al client di cui si occupa questo thread
    private DataInputStream dalClient; // Stream per ricevere messaggi dal client
    private DataOutputStream versoClient; // Stream per inviare messaggi al client
    private String messaggioClient;


    ServerThread(Socket client){
        this.client = client;
        try {

            dalClient = new DataInputStream( client.getInputStream() );
            versoClient = new DataOutputStream( client.getOutputStream() );

        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private static synchronized void entra(){
        clientConnessi++;
        System.out.println("Client connessi: " + clientConnessi);
    }
    private static synchronized void esce(){
        clientConnessi--;
        System.out.println("Client connessi: " + clientConnessi);
    }

    public void comunica(){

        entra();

        try {

            messaggioClient = dalClient.readLine();

            //Fino a quando il messaggio è qualcosa di diverso da ESCI
            while( messaggioClient != null && !messaggioClient.equalsIgnoreCase("ESCI") ){
                versoClient.writeBytes( messaggioClient.toUpperCase() + "\n" );

                //Devo leggere nuovamente la stringa inviata dal client
                messaggioClient = dalClient.readLine();
            }

            // Chiudo la connessione con quel client
            client.close();

        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        esce();

    }

    @Override
    public void run() {
        comunica();
    }
}
