package baseMultiClientServer;

public class MainServer {
    public static void main(String[] args) {
        baseMultiClientServer.ServerMulti m = new ServerMulti(6789);
        m.attendi();
    }
}
