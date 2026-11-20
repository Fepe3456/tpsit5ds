package es2;

import java.io.BufferedReader;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.Socket;
import java.util.ArrayList;

/**
 * classe che gestisce la comunicazione con un singolo client
 * per ogni client che si connette al server viene creato un thread di questa classe,
 * così il server può servire più client contemporaneamente
 * la classe tiene anche il conto di quanti client sono connessi
 */
public class ServerThread implements Runnable {

    /*creo un contatore condiviso tra tutte le istanze di ServerThread per sapere quanti client sono connessi al server*/
    private static int clientConnessi = 0;


    /*socket associato al client di cui si occupa questo thread*/
    private Socket client;
    /*stream per ricevere i messaggi inviati dal client*/
    private BufferedReader dalClient;
    /*stream per inviare i messaggi al client*/
    private DataOutputStream versoClient;

    //Creazione di un array per tenere conto delle registrazioni
    private ArrayList risposte = new ArrayList();
    int favorevoli=0, contrari=0;


    /**
     * costruttore per istanziare i due oggetti per lo scambio di dati
     * @param client socket del client accettato dal server, da cui si ricavano gli stream di ingresso e di uscita
     */
    public ServerThread(Socket client) {
        this.client = client;
        try {
            /*stream di ingresso: dal client verso il server*/
            dalClient = new BufferedReader(
                    new InputStreamReader(client.getInputStream()));
            /*stream di uscita: dal server verso il client*/
            versoClient = new DataOutputStream(client.getOutputStream());
        } catch (IOException e) {
            System.err.println(e.getMessage());
        }
    }

    /**
     * metodo privato per incrementare di uno il contatore dei client connessi
     * e stampare il nuovo numero.
     * synchronized è usato per evitare che più thread accedano contemporaneamente al contatore
     */
    private static synchronized void entra() {
        clientConnessi++;
        /* il numero è appena cambiato: lo stampa */
        stampaClientConnessi();
    }

    /**
     * metodo privato per decrementare di uno il contatore dei client connessi
     * e stampare il nuovo numero
     */
    private static synchronized void esce() {
        clientConnessi--;
        /* il numero è appena cambiato: lo stampa */
        stampaClientConnessi();
    }

    /**
     * metodo per stampare il numero di client connessi al server
     */
    private static synchronized void stampaClientConnessi() {
        System.out.println("Client collegati: " + clientConnessi);
    }
    /**
     * metodo per lo scambio di messaggi con il client che si è connesso
     */
    public void comunica() {
        /*una volta che il client si è connesso incremento il contatore con il metodo privato*/
        entra();
        try {
            /*leggo la stringa inviata dal client*/
            String riga = dalClient.readLine();
            /*fino a quando legge qualcosa e quel qualcosa è diverso da esci (maiuscolo o minuscolo)*/
            while (riga != null && !riga.equalsIgnoreCase("ESCI")) {

                // Se la risposta è valida, scrivo all'utente che è valida e la registro
                if( riga.equals("SI") ){
                    favorevoli++;
                    risposte.add( riga );
                    versoClient.writeBytes( "RISPOSTA REGISTRATA" ); // Scrivo al client con il DataOutputStream versoClient
                }
                else if( riga.equals("NO") ){
                    contrari++;
                    risposte.add( riga );
                    versoClient.writeBytes( "RISPOSTA REGISTRATA" ); // Scrivo al client con il DataOutputStream versoClient
                }

                //Se il client conoscere le statistiche dei risultati
                else if( riga.equals("RISULTATI") ) {
                    String str = ( favorevoli + " favorevoli -- " + contrari + " contrari -- " + (favorevoli+contrari) + " totali" );
                    versoClient.writeBytes( str );
                }

                else{
                    versoClient.writeBytes("COMANDO NON VALIDO!");
                }

                /*leggo nuovamente la stringa inviata dal client*/
                riga = dalClient.readLine();
            }
            /*una volta che il client invia "esci" il server invia "Arrivederci" e chiude la connessione con quel client*/
            versoClient.writeBytes("ARRIVEDERCI\n");
            client.close();
        } catch (IOException e) {
            System.err.println(e.getMessage());
        }
        /*dopo aver chiuso la connessione con il client decrementa il contatore con il metodo privato*/
        esce();
    }

    /**
     * metodo dell'interfaccia runnable che serve per far eseguire il codice del thread.
     * In questo caso richiama il metodo comunica
     */
    @Override
    public void run() {
        /*il thread appena avviato esegue la comunicazione con il suo client*/
        comunica();
    }
}

/*

Realizzare un programma con i socket TCP multiclient per simulare un sondaggio a cui partecipano più
client contemporaneamente. Il server tiene il conto dei voti favorevoli e dei voti contrari, che sono gli
stessi per tutti i client. Il client vota inviando SI oppure NO e il server risponde confermando il voto,
scrivendo VOTO REGISTRATO. Con il comando RISULTATI il server risponde con il numero di voti
favorevoli, di voti contrari e il totale, calcolati su tutti i client. Ogni altra riga riceve la risposta COMANDO
NON VALIDO. Anche in questo caso ESCI chiude la connessione con quel client. Più client possono votare
nello stesso istante: il conteggio non deve mai perdere un voto.

* */