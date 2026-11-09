public class MainServer {
    public static void main(String[] args) {
        ServerMulti s = new ServerMulti(6789);
        s.attendi();
    }
}
