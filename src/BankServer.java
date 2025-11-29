import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.ConcurrentHashMap;

public class BankServer {

    private static final int PORT = 5050;
    private static final ConcurrentHashMap<String, Account> accounts = new ConcurrentHashMap<>();

    public static void main(String[] args) {
        System.out.println("BankServer running on port " + PORT);

        int clientCounter = 0;

        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            while (true) {
                Socket client = serverSocket.accept();
                clientCounter++;
                System.out.println("Client #" + clientCounter + " connected.");

                ClientHandler handler = new ClientHandler(client, accounts, clientCounter);
                Thread t = new Thread(handler);
                t.start();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
