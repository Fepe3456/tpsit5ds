package es1;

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

            // Leggo l'obiettivo e lo invio subito al server
            System.out.print("Inserisci l'obiettivo: ");
            messaggioClient = tastiera.readLine();
            versoServer.writeBytes( messaggioClient + "\n" );

            do {
                // Leggo il messaggio del client e lo invio al server, fino a quando non scrive -1
                System.out.print("> Passi del giorno (-1 per terminare): ");
                messaggioClient = tastiera.readLine();
                versoServer.writeBytes(messaggioClient + "\n");

            } while( !messaggioClient.equalsIgnoreCase("-1") );

            // Stampo le risposte del server

            System.out.println("\n --- RISULTATI --- ");
            System.out.println( dalServer.readLine() );
            System.out.println( dalServer.readLine() );
            System.out.println( dalServer.readLine() );
            System.out.println( dalServer.readLine() );

            // Il client ha scritto ESCI, quindi chiudo la connessione con il server
            socket.close();

        } catch (IOException e) {
            throw new RuntimeException(e);
        }

    }

}

/*
Esercizio 1
Realizzare un programma con i Socket TCP in cui il client invia al server prima un obiettivo
giornaliero di passi, poi i passi fatti in ciascun giorno (almeno uno). Il valore -1 indica la fine
dei dati. Il server calcola:
1. In quanti giorni è stato raggiunto l'obiettivo (valore maggiore o uguale)
2. La serie più lunga di giorni consecutivi in cui è stato raggiunto
3. Il numero del giorno con più passi (a parità, il primo)
4. Per ogni giorno sotto l'obiettivo mancano dei passi: quanti ne mancano in tutto
Il server invia i risultati al client, che li stampa a video.
* */