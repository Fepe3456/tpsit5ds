import java.io.BufferedReader;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;

/**
 * classe che gestisce la comunicazione con un singolo client della chat
 * per ogni client che si connette al server viene creato un thread di questa classe
 * la classe tiene una lista condivisa degli stream di tutti i client collegati,
 * così ogni messaggio ricevuto può essere inoltrato agli altri
 */
public class ServerThread implements Runnable {

    /* static: una sola lista, condivisa da tutti i ServerThread.
     * Contiene lo stream di uscita di ogni client collegato.
     * Si usa solo nei metodi synchronized qui sotto. */
    private static List<DataOutputStream> clienti = new ArrayList<>();

    /* socket associato al client di cui si occupa questo thread */
    private Socket client;
    /* stream per ricevere i messaggi inviati dal client */
    private BufferedReader dalClient;
    /* stream per inviare i messaggi al client */
    private DataOutputStream versoClient;
    /* nome scelto dal client, è la prima riga che invia */
    private String nome;

    /**
     * costruttore per istanziare i due oggetti per lo scambio di dati
     * @param client socket del client accettato dal server, da cui si ricavano gli stream di ingresso e di uscita
     */
    public ServerThread(Socket client) {
        this.client = client;
        try {
            /* stream di ingresso: dal client verso il server */
            dalClient = new BufferedReader(
                    new InputStreamReader(client.getInputStream()));
            /* stream di uscita: dal server verso il client */
            versoClient = new DataOutputStream(client.getOutputStream());
        } catch (IOException e) {
            System.err.println(e.getMessage());
        }
    }

    /**
     * metodo privato per aggiungere alla lista lo stream di un client appena collegato.
     * synchronized è usato per evitare che più thread modifichino la lista contemporaneamente
     * @param out stream di uscita del client da aggiungere
     */
    private static synchronized void aggiungi(DataOutputStream out) {
        clienti.add(out);
    }

    /**
     * metodo privato per togliere dalla lista lo stream di un client che si è scollegato
     * @param out stream di uscita del client da rimuovere
     */
    private static synchronized void rimuovi(DataOutputStream out) {
        clienti.remove(out);
    }

    /**
     * metodo privato che manda il messaggio a tutti i client collegati tranne a chi lo ha scritto.
     * synchronized: un solo thread alla volta scrive, i messaggi non si mescolano
     * @param messaggio testo da inviare agli altri client
     * @param mittente stream del client che ha scritto il messaggio, a cui il messaggio non viene rimandato
     */
    private static synchronized void trasmetti(String messaggio, DataOutputStream mittente) {
        /* scorre la lista di tutti i client collegati */
        for (DataOutputStream out : clienti) {
            /* salta il mittente: non riceve il proprio messaggio */
            if (out != mittente) {
                try {
                    /* invia il messaggio, il \n indica la fine della riga */
                    out.writeBytes(messaggio + "\n");
                } catch (IOException e) {
                    System.err.println(e.getMessage());
                }
            }
        }
    }

    /**
     * metodo per lo scambio di messaggi con il client che si è connesso
     * legge il nome, avvisa gli altri che è entrato, inoltra ogni riga ricevuta
     * finché il client non scrive ESCI, poi avvisa che è uscito e chiude la connessione
     */
    public void comunica() {
        /* il client si è connesso: il suo stream entra nella lista */
        aggiungi(versoClient);
        try {
            /* la prima riga inviata dal client è il suo nome */
            nome = dalClient.readLine();
            /* avvisa gli altri client che è entrato */
            trasmetti("*** " + nome + " e' entrato", versoClient);
            /* legge la prima riga di chat scritta dal client */
            String riga = dalClient.readLine();
            /* fino a quando legge qualcosa e quel qualcosa è diverso da esci (maiuscolo o minuscolo) */
            while (riga != null && !riga.equalsIgnoreCase("ESCI")) {
                /* inoltra a tutti gli altri la riga preceduta dal nome di chi l'ha scritta */
                trasmetti(nome + ": " + riga, versoClient);
                /* legge la riga successiva inviata dal client */
                riga = dalClient.readLine();
            }
        } catch (IOException e) {
            System.err.println(e.getMessage());
        }
        /* il client esce: lo toglie dalla lista e avvisa gli altri */
        rimuovi(versoClient);
        trasmetti("*** " + nome + " e' uscito", versoClient);
        try {
            /* chiude la connessione con questo client */
            client.close();
        } catch (IOException e) {
            System.err.println(e.getMessage());
        }
    }

    /**
     * metodo dell'interfaccia runnable che serve per far eseguire il codice del thread.
     * In questo caso richiama il metodo comunica
     */
    @Override
    public void run() {
        /* il thread appena avviato esegue la comunicazione con il suo client */
        comunica();
    }
}