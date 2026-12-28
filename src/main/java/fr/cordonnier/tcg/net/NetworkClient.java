package fr.cordonnier.tcg.net;

import javafx.application.Platform;
import java.io.*;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

/** Transport seul : aucune règle de jeu. Les rappels arrivent sur le thread JavaFX. */
public class NetworkClient {
    public interface Listener {
        void onConnected();
        void onMessage(String line);
        void onError(String message);
    }

    private static final String SERVER_IP = "51.77.150.177";
    private static final int SERVER_PORT = 2230;

    private final Listener listener;
    private Socket socket;
    private PrintWriter out;

    public NetworkClient(Listener listener) { this.listener = listener; }

    public void connect(String pseudo, int room) {
        Thread thread = new Thread(() -> listen(pseudo, room));
        thread.setDaemon(true);
        thread.start();
    }

    private void listen(String pseudo, int room) {
        try {
            socket = new Socket(SERVER_IP, SERVER_PORT);
            out = new PrintWriter(new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8), true);
            BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
            out.println("JOIN:" + room + ":" + pseudo);
            String welcome = in.readLine();
            if (welcome == null || welcome.startsWith("ERROR:")) {
                String reason = welcome == null ? "Serveur fermé." : welcome.substring(6);
                Platform.runLater(() -> listener.onError(reason));
                close();
                return;
            }
            Platform.runLater(listener::onConnected);
            for (String line = in.readLine(); line != null; line = in.readLine()) {
                String message = line;
                Platform.runLater(() -> listener.onMessage(message));
            }
            Platform.runLater(() -> listener.onError("Connexion fermée."));
        } catch (IOException e) {
            Platform.runLater(() -> listener.onError("Connexion impossible : " + e.getMessage()));
        }
    }

    public void send(String line) { if (out != null) out.println(line); }

    public void close() {
        try {
            if (socket != null) socket.close();
        } catch (IOException ignored) {
            // la connexion est déjà fermée
        }
    }
}
