package es1_rivisto;

public class MainClient {
    public static void main(String[] args) {
        Client client = new Client();
        client.connetti();
        client.comunica();
    }
}
