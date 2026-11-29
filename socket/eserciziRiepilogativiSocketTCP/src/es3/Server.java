package es3;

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

                if( !messaggioClient.equals("ESCI") ) {

                    // Metto in un array la stringa divisa da spazio in modo da controllare la struttura "OPERAZIONE a b"
                    String[] testo = messaggioClient.trim().split(" ");
                    int risultato;

                    if (testo[0].equals("SOMMA")) {
                        risultato = Integer.parseInt(testo[1]) + Integer.parseInt(testo[2]);
                        messaggioServer = String.valueOf(risultato);
                    } else if (testo[0].equals("SOTTRAZIONE")) {
                        if (Integer.parseInt(testo[2]) == 0) {
                            messaggioServer = "Non si può dividere per 0!";
                        } else {
                            risultato = Integer.parseInt(testo[1]) - Integer.parseInt(testo[2]);
                            messaggioServer = String.valueOf(risultato);
                        }
                    } else if (testo[0].equals("MOLTIPLICAZIONE")) {
                        risultato = Integer.parseInt(testo[1]) * Integer.parseInt(testo[2]);
                        messaggioServer = String.valueOf(risultato);
                    } else if (testo[0].equals("DIVISIONE")) {
                        risultato = Integer.parseInt(testo[1]) / Integer.parseInt(testo[2]);
                        messaggioServer = String.valueOf(risultato);
                    } else {
                        messaggioServer = "Operazione non riconosciuta!";
                    }

                }
                else{
                    messaggioServer = "Connessione interrotta!";
                }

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

/*
Esercizio 3
Il client invia al server una serie di comandi nel formato OPERAZIONE a b, con a e b interi.
Le operazioni ammesse sono SOMMA, SOTTRAI, MOLTIPLICA e DIVIDI. Per ogni
comando il server risponde con il risultato, oppure con un messaggio di errore in caso di
operazione sconosciuta o divisione per zero. Con il comando ESCI il server invia il numero di
operazioni eseguite correttamente e chiude la connessione. Il client stampa a video ogni
risposta.
NB: la divisione è tra interi. Si assuma che il formato dei comandi sia corretto. I comandi
possono essere inseriti dall'utente o scritti nel codice.
* */