import java.io.BufferedReader;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.Socket;

/**
 * classe che rappresenta il client della chat
 * essendo Runnable usa due thread: il metodo run() è il thread che riceve i messaggi,
 * il main invia quelli scritti da tastiera, così si può ricevere mentre si scrive
 */
public class Client implements Runnable {

    /* nome (o indirizzo) del computer su cui gira il server: localhost = questo computer */
    private String nomeServer = "localhost";
    /* numero della porta su cui il server della chat è in ascolto */
    private int porta = 6790;
    /* socket del client, rappresenta la connessione con il server */
    private Socket mio;
    /* serve per leggere ciò che l'utente scrive da tastiera */
    private BufferedReader tastiera;
    /* stream per inviare i messaggi al server */
    private DataOutputStream versoServer;
    /* stream per ricevere i messaggi dal server */
    private BufferedReader dalServer;

    /**
     * metodo che serve per collegare il client al server
     * crea il socket verso il server (nome e porta) e prepara gli stream
     * se la connessione non riesce stampa un messaggio e il socket resta null
     */
    public void connetti() {
        try {
            /* collega la tastiera allo standard input */
            tastiera = new BufferedReader(
                    new InputStreamReader(System.in));
            /* tenta la connessione al server: se non è in ascolto lancia IOException */
            mio = new Socket(nomeServer, porta);
            /* stream di uscita: dal client verso il server */
            versoServer = new DataOutputStream(mio.getOutputStream());
            /* stream di ingresso: dal server verso il client */
            dalServer = new BufferedReader(
                    new InputStreamReader(mio.getInputStream()));
        } catch (IOException e) {
            System.err.println("Connessione non riuscita: " + e.getMessage());
        }
    }

    /**
     * metodo che gestisce l'invio dei messaggi al server
     * chiede il nome all'utente e lo invia, fa partire il thread che riceve i messaggi,
     * poi invia ogni riga scritta da tastiera finché l'utente non scrive ESCI
     */
    public void comunica() {
        /* mio è null se connetti() non è riuscito: in quel caso non si fa nulla */
        if (mio != null) {
            try {
                System.out.println("Come ti chiami?");
                String nome = tastiera.readLine();
                /* il primo messaggio inviato al server è il nome dell'utente */
                versoServer.writeBytes(nome + "\n");

                /* parte il thread che esegue run(): riceve i messaggi degli altri */
                new Thread(this).start();

                /* legge la prima riga scritta dall'utente */
                String riga = tastiera.readLine();
                /* fino a quando legge qualcosa e quel qualcosa è diverso da esci (maiuscolo o minuscolo) */
                while (riga != null && !riga.equalsIgnoreCase("ESCI")) {
                    /* invia la riga al server, "\n" indica la fine del messaggio */
                    versoServer.writeBytes(riga + "\n");
                    /* legge la riga successiva scritta dall'utente */
                    riga = tastiera.readLine();
                }
                /* avvisa il server che il client esce e chiude la connessione */
                versoServer.writeBytes("ESCI\n");
                mio.close();
            } catch (IOException e) {
                System.err.println(e.getMessage());
            }
        }
    }

    /**
     * metodo dell'interfaccia runnable eseguito dal thread che riceve i messaggi
     * stampa tutto ciò che arriva dal server finché la connessione non viene chiusa
     */
    @Override
    public void run() {
        try {
            /* legge il primo messaggio inviato dal server */
            String messaggio = dalServer.readLine();
            /* quando il socket viene chiuso readLine restituisce null e il thread termina */
            while (messaggio != null) {
                System.out.println(messaggio);
                messaggio = dalServer.readLine();
            }
        } catch (IOException e) {
            /* il socket è stato chiuso dal client: è la fine normale, non c'è nulla da fare */
        }
    }
}