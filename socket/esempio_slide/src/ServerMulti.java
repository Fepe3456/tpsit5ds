import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

public class ServerMulti {
    private int porta;
    private ServerSocket server;
    private Contatore contatore = new Contatore();

    public ServerMulti(int porta) {
        this.porta = porta;
    }

    public void attendi() {
        try {
            server = new ServerSocket(porta);
            System.out.println("Server partito, porta " + porta);
            while (true) {
                Socket client = server.accept();
                Thread th = new Thread(
                    new ServerThread(client, contatore));
                th.start();
            }
        } catch (IOException e) {
            System.err.println(e.getMessage());
        }
    }
}
