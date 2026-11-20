package es3;

import es2.ServerThread;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

/**
 * classe che rappresenta il server multi-client
 * accetta le connessioni dei client e per ognuno fa partire un thread della classe ServerThread
 */
public class ServerMulti {

    /* numero della porta su cui il server si mette in ascolto */
    private int porta;
    /* socket del server, serve per accettare i client che si connettono */
    private ServerSocket server;

    /**
     * costruttore della classe ServerMulti
     * @param porta numero della porta su cui il server attende i client
     */
    public ServerMulti(int porta) {
        this.porta = porta;
    }

    /**
     * metodo che serve per attendere che un client tenti di connettersi alla porta del server
     * per ogni client che si connette viene creato un thread della classe ServerThread
     * a cui viene associato il client
     */
    public void attendi() {
        try {
            /* il server si mette in ascolto sulla porta (una volta sola) */
            server = new ServerSocket(porta);
            System.out.println("Server partito, porta " + porta);
            while (true) {
                /* il programma si ferma qui finché un client non si connette */
                Socket client = server.accept();
                /* un nuovo thread gestisce la comunicazione con questo client,
                   così il server torna subito ad aspettare il client successivo */
                Thread th = new Thread(new ServerThread(client));
                th.start();
            }
        } catch (IOException e) {
            System.err.println(e.getMessage());
        }
    }
}