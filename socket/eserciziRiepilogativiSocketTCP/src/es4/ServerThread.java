package es4;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.Socket;

public class ServerThread implements  Runnable {

    // Creo un contatore condiviso tra tutte le istanze di ServerThread per sapere quanti client sono connessi al server
    private static int clientConnessi = 0;

    private static int pezzi = 50; // Mi serve nello specifico per l'esercizio 4
    private int pezziClient = 0; // Mi serve nello specifico per l'esercizio 4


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

    private static synchronized void aggiungiPezzi(int quantità){
        pezzi += quantità;
    }
    private static synchronized void rimuoviPezzi(int quantità){
        pezzi -= quantità;
    }
    private static synchronized int leggiPezzi(){
        return pezzi;
    }

    public void comunica(){

        entra();

        try {

            messaggioClient = dalClient.readLine();

            //Fino a quando il messaggio è qualcosa di diverso da ESCI
            while( messaggioClient != null && !messaggioClient.equalsIgnoreCase("ESCI") ){

                String[] comando = messaggioClient.trim().split(" ");

                int n;

                if( comando[0].equals("GIACENZA") ){
                    messaggioServer = "In magazzino sono presenti " + leggiPezzi() + " pezzi";
                }
                else if( comando[0].equals("PRELEVA") ){
                    n = Integer.parseInt( comando[1] );
                    if( n > 0 && n <= leggiPezzi() ) {
                        rimuoviPezzi(n);
                        pezziClient += n;
                        messaggioServer = "Hai prelevato " + comando[1] + " pezzi";
                    }
                    else{
                        messaggioServer = "Non puoi prelevare " + n + " pezzi!";
                    }
                }
                else if( comando[0].equals("RESTITUISCI") ){
                    n = Integer.parseInt( comando[1] );
                    if( n > 0 && n <= pezziClient ) {
                        aggiungiPezzi(n);
                        pezziClient -= n;
                        messaggioServer = "Hai restituito " + comando[1] + " pezzi";
                    }
                    else{
                        messaggioServer = "Non puoi restituire " + n + " pezzi!";
                    }
                }
                else{
                    messaggioServer = "Comando non valido!";
                }

                versoClient.writeBytes( messaggioServer + "\n" );

                //Devo leggere nuovamente la stringa inviata dal client
                messaggioClient = dalClient.readLine();

            }

            if( messaggioClient.equals("ESCI") ){
                messaggioServer = "Il client possiede " + pezziClient + " pezzi";
                versoClient.writeBytes( messaggioServer + "\n");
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

/*

Esercizio 4
Il server gestisce più client contemporaneamente, con un thread per ogni client. All'avvio il
magazzino contiene 50 pezzi, condivisi tra tutti i client. Comandi:
1. GIACENZA: il server risponde con il numero di pezzi disponibili
2. PRELEVA n: se n è maggiore di zero e non supera la giacenza, i pezzi vengono
assegnati al client, altrimenti viene inviato un errore
3. RESTITUISCI n: se n è maggiore di zero e non supera i pezzi in possesso del client,
questi tornano in magazzino, altrimenti viene inviato un errore
4. ESCI: il server invia il numero di pezzi ancora in possesso del client e chiude la
connessione
L'accesso alla giacenza deve essere sincronizzato. Il client stampa a video ogni risposta.

* */