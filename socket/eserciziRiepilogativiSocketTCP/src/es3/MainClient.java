package baseClientServer;

public class MainClient {
    static void main() {
        Client client = new Client();
        client.connetti();
        client.comunica();
    }
}
