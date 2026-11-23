package multiClient;

import es1.Server;

public class MainServer {
    public static void main(String[] args) {
        Server server = new Server();
        server.attendi();
        server.comunica();
    }
}

