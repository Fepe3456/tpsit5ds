package es3;

import java.io.BufferedReader;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.Socket;

/**
 * classe che rappresenta il client
 * si connette al server, legge le righe scritte da tastiera, le invia al server
 * e stampa la risposta ricevuta, finché l'utente non scrive ESCI
 */
public class Client {

    /* nome (o indirizzo) del computer su cui gira il server: localhost = questo computer */
    private String nomeServer = "localhost";
    /* numero della porta su cui il server è in ascolto */
    private int porta = 6789;
    /* socket del client, rappresenta la connessione con il server */
    private Socket mioSocket;
    /* serve per leggere ciò che l'utente scrive da tastiera */
    private BufferedReader tastiera;
    /* stream per inviare i messaggi al server */
    private DataOutputStream versoServer;
    /* stream per ricevere i messaggi dal server */
    private BufferedReader dalServer;
    /* ultima riga scritta dall'utente e inviata al server */
    private String messaggioClient;
    /* ultima riga ricevuta dal server */
    private String messaggioServer;

    /**
     * metodo che serve per collegare il client al server
     * crea il socket verso il server (nome e porta) e prepara gli stream
     * per leggere dalla tastiera, inviare al server e ricevere dal server
     */
    public void connetti() {
        try {
            /* collega la tastiera allo standard input */
            tastiera = new BufferedReader(
                    new InputStreamReader(System.in));
            /* tenta la connessione al server: se non è in ascolto lancia IOException */
            mioSocket = new Socket(nomeServer, porta);
            /* stream di uscita: dal client verso il server */
            versoServer = new DataOutputStream(
                    mioSocket.getOutputStream());
            /* stream di ingresso: dal server verso il client */
            dalServer = new BufferedReader(
                    new InputStreamReader(mioSocket.getInputStream()));
        } catch (IOException e) {
            System.err.println(e.getMessage());
        }
    }

    /**
     * metodo che gestisce la comunicazione con il server
     * ripete: legge una riga da tastiera, la invia al server, legge la risposta e la stampa
     * si ferma quando l'utente scrive ESCI, poi chiude il socket
     */
    public void comunica() {
        try {
            int debug = 0;
            do {
                if ( debug == 0 ){
                    debug++;
                    System.out.println("Inserisci il nome: ");
                    messaggioClient = tastiera.readLine();
                }
                else {
                    /* stampa il prompt e aspetta che l'utente scriva una riga */
                    System.out.print("> ");
                    messaggioClient = tastiera.readLine();
                /* invia la riga al server, "\n" indica la fine del messaggio */
                versoServer.writeBytes(messaggioClient + "\n");
                /* aspetta la risposta del server e la stampa */
                messaggioServer = dalServer.readLine();
                System.out.println(messaggioServer);
            } while (!messaggioClient.equalsIgnoreCase("ESCI"));
            /* l'utente ha scritto ESCI: chiude la connessione con il server */
            mioSocket.close();
        } catch (IOException e) {
            System.err.println(e.getMessage());
        }
    }
}