public class Contatore {
    private int clientConnessi = 0;
    private int messaggiRicevuti = 0;

    public synchronized void entra() {
        clientConnessi++;
        System.out.println("Client attivi: " + clientConnessi);
    }

    public synchronized void esce() {
        clientConnessi--;
        System.out.println("Client attivi: " + clientConnessi);
    }

    public synchronized void nuovoMessaggio() {
        messaggiRicevuti++;
    }
}
