import java.io.BufferedReader;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.Socket;

public class Client {
    private String nomeServer = "localhost";
    private int porta = 6789;
    private Socket mio;
    private BufferedReader tastiera;
    private DataOutputStream versoServer;
    private BufferedReader dalServer;
    private String messaggioClient;
    private String messaggioServer;

    public void connetti() {
        try {
            tastiera = new BufferedReader(
                new InputStreamReader(System.in));
            mio = new Socket(nomeServer, porta);
            versoServer = new DataOutputStream(
                mio.getOutputStream());
            dalServer = new BufferedReader(
                new InputStreamReader(mio.getInputStream()));
        } catch (IOException e) {
            System.err.println(e.getMessage());
        }
    }

    public void comunica() {
        try {
            do {
                System.out.print("> ");
                messaggioClient = tastiera.readLine();
                versoServer.writeBytes(messaggioClient + "\n");
                messaggioServer = dalServer.readLine();
                System.out.println(messaggioServer);
            } while (!messaggioClient.equalsIgnoreCase("ESCI"));
            mio.close();
        } catch (IOException e) {
            System.err.println(e.getMessage());
        }
    }
}
