import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class ClientHandler implements Runnable {

    private final Socket clientSocket;
    private final ConcurrentHashMap<String, Account> accounts;
    private final int clientId;

    public ClientHandler(Socket clientSocket, ConcurrentHashMap<String, Account> accounts, int clientId) {
        this.clientSocket = clientSocket;
        this.accounts = accounts;
        this.clientId = clientId;
    }

    @Override
    public void run() {
        System.out.println("Client #" + clientId + " connected: " + clientSocket.getRemoteSocketAddress());
        try (
            BufferedReader in = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()));
            PrintWriter out = new PrintWriter(clientSocket.getOutputStream(), true)
        ) {
            out.println("Welcome to the Multithreaded Bank Server!");
            out.println("You are client #" + clientId);
            out.println("Type HELP for commands.");

            String line;
            while ((line = in.readLine()) != null) {
                String response = handleCommand(line.trim());
                out.println(response);
                if (response.equalsIgnoreCase("Goodbye!")) break;
            }
        } catch (IOException e) {
            System.out.println("Client #" + clientId + " disconnected.");
        } finally {
            try { clientSocket.close(); } catch (IOException ignore) {}
        }
    }

    private String handleCommand(String input) {
        String[] parts = input.split("\\s+");
        String cmd = parts[0].toUpperCase();

        switch (cmd) {
            case "HELP": return getHelp();
            case "CREATE": return create(parts);
            case "DEPOSIT": return deposit(parts);
            case "WITHDRAW": return withdraw(parts);
            case "BALANCE": return balance(parts);
            case "HISTORY": return history(parts);
            case "LIST": return list();
            case "QUIT": return "Goodbye!";
            default: return "Unknown command. Type HELP.";
        }
    }

    private String getHelp() {
        return "Commands:\n" +
               "CREATE <id>\n" +
               "DEPOSIT <id> <amount>\n" +
               "WITHDRAW <id> <amount>\n" +
               "BALANCE <id>\n" +
               "HISTORY <id>\n" +
               "LIST\n" +
               "QUIT";
    }

    private String create(String[] parts) {
        if (parts.length != 2) return "Usage: CREATE <id>";
        String id = parts[1];
        Account existing = accounts.putIfAbsent(id, new Account(id));
        return existing == null ? "Account created." : "Account already exists.";
    }

    private String deposit(String[] parts) {
        if (parts.length != 3) return "Usage: DEPOSIT <id> <amount>";
        Account acc = accounts.get(parts[1]);
        if (acc == null) return "No such account.";

        double amt;
        try { amt = Double.parseDouble(parts[2]); }
        catch (Exception e) { return "Invalid amount."; }

        acc.deposit(amt);
        return "Deposited. New balance: " + acc.getBalance();
    }

    private String withdraw(String[] parts) {
        if (parts.length != 3) return "Usage: WITHDRAW <id> <amount>";
        Account acc = accounts.get(parts[1]);
        if (acc == null) return "No such account.";

        double amt;
        try { amt = Double.parseDouble(parts[2]); }
        catch (Exception e) { return "Invalid amount."; }

        boolean ok = acc.withdraw(amt);
        return ok ? "Withdrawn. New balance: " + acc.getBalance() : "Insufficient funds.";
    }

    private String balance(String[] parts) {
        if (parts.length != 2) return "Usage: BALANCE <id>";
        Account acc = accounts.get(parts[1]);
        return acc == null ? "No such account." : "Balance: " + acc.getBalance();
    }

    private String history(String[] parts) {
        if (parts.length != 2) return "Usage: HISTORY <id>";
        Account acc = accounts.get(parts[1]);
        if (acc == null) return "No such account.";
        List<String> h = acc.getHistorySnapshot();
        return String.join("\n", h);
    }

    private String list() {
        if (accounts.isEmpty()) return "No accounts.";
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<String, Account> e : accounts.entrySet()) {
            sb.append(e.getKey()).append(" (").append(e.getValue().getBalance()).append(")\n");
        }
        return sb.toString();
    }
}
