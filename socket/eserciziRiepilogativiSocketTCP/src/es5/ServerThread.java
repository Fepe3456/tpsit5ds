package es5;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.Socket;

public class ServerThread implements  Runnable {

    // Creo un contatore condiviso tra tutte le istanze di ServerThread per sapere quanti client sono connessi al server
    private static int clientConnessi = 0;

    private static int baseAsta = 100;
    private static int offertaMaggiore=baseAsta; // Serve per questo esercizio (esercizio 5)
    private int numeroOfferteAccettate = 0;
    private int ultimaOffertaClient = 0;

    private Socket client; // Socket associato al client di cui si occupa questo thread
    private DataInputStream dalClient; // Stream per ricevere messaggi dal client
    private DataOutputStream versoClient; // Stream per inviare messaggi al client
    private String messaggioClient;
    private String messaggioServer;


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

    private static synchronized int leggiOffertaMaggiore(){
        return offertaMaggiore;
    }
    private synchronized String offriX(int n){
        String messaggio = "";
        if( n > baseAsta ){
            if( n > offertaMaggiore ){
                messaggio = "La tua offerta (" + n + ") diventa la migliore offerta!";
                offertaMaggiore = n;
                numeroOfferteAccettate++;
            }
            else{
                messaggio = "La tua offerta (" + n + ") non supera l'offerta più alta (" + offertaMaggiore + ") !";
            }
        }
        else{
            messaggio = "La tua offerta non supera la base d'asta!";
        }
        return messaggio;
    }

    public void comunica(){

        entra();

        try {

            do{

                // Leggo la stringa inviata dal client
                messaggioClient = dalClient.readLine();

                String[] comando = messaggioClient.trim().split(" ");

                if( comando[0].equals("ESCI") ){
                    messaggioServer = "Hai effettuato " + numeroOfferteAccettate + " offerte accettate ... e";
                    if( ultimaOffertaClient == leggiOffertaMaggiore() ){
                        messaggioServer += " sei il miglior offerente!";
                    }
                    else{
                        messaggioServer += " purtroppo non sei il miglio offerente";
                    }
                }
                else if( comando[0].equals("STATO") ){
                    messaggioServer = "L'offerta più alta al momento è " + leggiOffertaMaggiore();
                }
                else if( comando[0].equals("OFFRI") ){
                    int n = Integer.parseInt( comando[1] );
                    ultimaOffertaClient = n;
                    messaggioServer = offriX(n);
                }

                versoClient.writeBytes( messaggioServer + "\n" );

            } while( messaggioClient != null && !messaggioClient.equalsIgnoreCase("ESCI") );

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
