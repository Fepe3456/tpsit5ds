package es1;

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

            int obiettivo = Integer.parseInt( dalClient.readLine() );
            int giorniObiettivo=0, giornoMax=0, maxPassi=0, giorniNoObiettivo=0;
            int serieCorrente=0, serieMassima=0;
            int giorno = 0;
            int passi;

            do{

                messaggioClient = dalClient.readLine();
                passi = Integer.parseInt( messaggioClient );

                giorno++;

                if( passi != -1 ){
                    //Controllo se è stato raggiunto l'obiettivo
                    if( passi >= obiettivo ){
                        giorniObiettivo++;
                        serieCorrente++;
                        if(serieCorrente>serieMassima){
                            serieMassima = serieCorrente;
                        }
                    }
                    else{
                        serieCorrente=0; //Altrimenti si interrompe la serie
                        giorniNoObiettivo++;
                    }

                    if( passi > maxPassi ){
                        giornoMax = giorno;
                        maxPassi = passi;
                    }

                }

            } while( !messaggioClient.equalsIgnoreCase("-1") );

            versoClient.writeBytes( "Hai raggiunto l'obiettivo per " + giorniObiettivo + " giorni \n");
            versoClient.writeBytes( "Serie massima: " + serieMassima + " giorni \n");
            versoClient.writeBytes( "Il giorno con più passi: " + giornoMax + "° giorno \n");
            versoClient.writeBytes( "Giorni sotto l'obiettivo: " + giorniNoObiettivo + " giorni \n");

            // Se voglio chiudere la connessione del server
            // server.close();

        } catch (IOException e) {
            throw new RuntimeException(e);
        }

    }

}
