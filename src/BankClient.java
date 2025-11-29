import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

public class BankClient {
public static void main(String[] args) {
    System.out.println("BankClient starting...");  // DEBUG LINE

    String host = "localhost";
    int port = 5050;


        try (
            Socket socket = new Socket(host, port);
            BufferedReader serverIn = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            PrintWriter serverOut = new PrintWriter(socket.getOutputStream(), true);
            BufferedReader userIn = new BufferedReader(new InputStreamReader(System.in))
        ) {
            for (int i = 0; i < 3; i++) {
                System.out.println(serverIn.readLine());
            }

            while (true) {
                System.out.print("> ");
                String input = userIn.readLine();
                serverOut.println(input);

                String response = serverIn.readLine();
                if (response == null) break;

                System.out.println(response);

                if (response.equalsIgnoreCase("Goodbye!")) break;
            }

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
