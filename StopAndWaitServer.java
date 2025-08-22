import java.io.*;
import java.net.*;

public class StopAndWaitServer {
    private static final int PORT = 9876;

    public static void main(String[] args) throws IOException {
        ServerSocket serverSocket = new ServerSocket(PORT);
        System.out.println("Server started. Waiting for client...");

        Socket clientSocket = serverSocket.accept();
        System.out.println("Client connected.");

        BufferedReader in = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()));
        PrintWriter out = new PrintWriter(clientSocket.getOutputStream(), true);

        int expectedSeqNum = 0;

        String inputLine;
        while ((inputLine = in.readLine()) != null) {
            // inputLine format: seqNum:data
            String[] parts = inputLine.split(":", 2);
            int seqNum = Integer.parseInt(parts[0]);
            String data = parts[1];

            System.out.println("Received frame: SeqNum = " + seqNum + ", Data = " + data);

            if (seqNum == expectedSeqNum) {
                System.out.println("Frame accepted.");
                // Send ACK
                out.println("ACK:" + seqNum);
                expectedSeqNum = 1 - expectedSeqNum;  // Toggle expected seq number
            } else {
                System.out.println("Duplicate frame received, resending last ACK.");
                // Resend last ACK
                out.println("ACK:" + (1 - expectedSeqNum));
            }
        }

        clientSocket.close();
        serverSocket.close();
    }
}
