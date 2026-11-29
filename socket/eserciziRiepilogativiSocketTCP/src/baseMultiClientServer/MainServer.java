package baseMultiClientServer;

public class MainServer {
    public static void main(String[] args) {
        ServerMulti m = new ServerMulti(6789);
        m.attendi();
    }
}
