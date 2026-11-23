package es1_rivisto;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.Socket;

public class Client {

    // Servono l'ip e la porta
    private String ipServer = "localhost";
    private int porta = 6789;

    // Serve il Socket client
    private Socket socket;

    // Le variabili per i messaggi da inviare al Server e riceverli dal server
    // Nell'eserizio bisogna usare DataInputStream
    private DataInputStream dalServer;
    private DataOutputStream versoServer;

    // Per leggere da tastiera --> alternativa a BufferReader
    private DataInputStream tastiera;


    public void connetti(){
        try {

            // Istanziare il socket
            socket = new Socket(ipServer, porta);

            dalServer = new DataInputStream( socket.getInputStream() );
            versoServer = new DataOutputStream( socket.getOutputStream() );

            tastiera = new DataInputStream( System.in );

        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }


    public void comunica(){

        try{

            System.out.println(" Scrivi 'ESCI' se vuoi terminare la conversazione");
            String messaggio = "";

            do {

                System.out.print("> ");
                // messaggio = "1,2,3,4,5,6,7,8,9,10";
                messaggio = tastiera.readLine();

                // Invio al server
                // Serve \n perché è il carattere che indica la
                versoServer.writeBytes(messaggio + "\n");

                // Con readLine() leggiamo la risposta del server
                System.out.println("SERVER>" + dalServer.readLine());


            }while( ! messaggio.equalsIgnoreCase("ESCI") );

        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

}
