package es2;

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

            // Leggo il messaggio del client
            messaggioClient = dalClient.readLine();


            boolean length=false, maiuscola=false, minuscola=false, cifra=false, speciale=false, consecutivi=false;

            for(int i=0; i<messaggioClient.length(); i++){
                char c = messaggioClient.charAt(i);
                if( Character.isUpperCase(c) ){
                    maiuscola = true;
                }
                else if( Character.isLowerCase(c) ){
                    minuscola = true;
                }
                if( Character.isDigit(c) ){
                    cifra = true;
                }
                if( !Character.isLetterOrDigit(c) ){
                    speciale = true;
                }
                if( i>0 && messaggioClient.charAt(i)==messaggioClient.charAt(i-1) ){
                    consecutivi = true;
                }
            }
            if( messaggioClient.length() < 8  ){
                length = true;
            }

            int non_rispettate = 0;
            if( !maiuscola ){
                non_rispettate++;
            }
            if( !minuscola ){
                non_rispettate++;
            }
            if( !cifra ){
                non_rispettate++;
            }
            if( !speciale ){
                non_rispettate++;
            }
            if( consecutivi ){
                non_rispettate++;
            }

            if( non_rispettate == 0 ){
                messaggioServer = "FORTE";
            }
            else if( non_rispettate == 1 ){
                messaggioServer = "MEDIA";
            }
            else{
                messaggioServer = "DEBOLE";
            }

            // Invio al client la risposta del server
            versoClient.writeBytes( messaggioServer + "\n" );

            // Se voglio chiudere la connessione del server
            server.close();

        } catch (IOException e) {
            throw new RuntimeException(e);
        }

    }

}
