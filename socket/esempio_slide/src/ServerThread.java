import java.io.BufferedReader;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.Socket;

public class ServerThread implements Runnable {
    private Socket client;
    private BufferedReader dalClient;
    private DataOutputStream versoClient;
    private Contatore contatore;

    public ServerThread(Socket client, Contatore contatore) {
        this.client = client;
        this.contatore = contatore;
        try {
            dalClient = new BufferedReader(
                new InputStreamReader(client.getInputStream()));
            versoClient = new DataOutputStream(
                client.getOutputStream());
        } catch (IOException e) {
            System.err.println(e.getMessage());
        }
    }

    public void comunica() {
        contatore.entra();
        try {
            String riga = dalClient.readLine();
            while (riga != null && !riga.equalsIgnoreCase("ESCI")) {
                contatore.nuovoMessaggio();
                versoClient.writeBytes(riga.toUpperCase() + "\n");
                riga = dalClient.readLine();
            }
            versoClient.writeBytes("ARRIVEDERCI\n");
            client.close();
        } catch (IOException e) {
            System.err.println(e.getMessage());
        }
        contatore.esce();
    }

    @Override
    public void run() {
        comunica();
    }
}
