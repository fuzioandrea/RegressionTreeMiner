package server;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

/**
 * La classe MultiServer gestisce l'accettazione delle connessioni in ingresso.
 * Implementa un server multithread in ascolto su una determinata porta, 
 * in grado di accettare più client contemporaneamente delegando la gestione 
 * di ciascuno a un thread dedicato.
 */
public class MultiServer {
	
    /** La porta su cui il server rimane in ascolto. Il valore di default è 8080. */
    private int PORT = 8080;

    /**
     * Costruisce un server in ascolto sulla porta specificata e avvia il ciclo di attesa.
     * 
     * @param port la porta su cui avviare il server
     */
    public MultiServer(int port) {
        this.PORT = port;
        run();
    }

    /**
     * Costruisce un server in ascolto sulla porta di default (8080) e avvia il ciclo di attesa.
     */
    public MultiServer() {
        run();
    }

    /**
     * Avvia il ServerSocket e definisce il ciclo infinito per l'accettazione 
     * di nuove connessioni client. Per ogni nuova connessione, genera un thread 
     * ServerOneClient indipendente.
     */
    private void run() {
        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            System.out.println("Server avviato e in ascolto sulla porta: " + PORT);
            
            while (true) {
                // Accetta le connessioni in ingresso da mapClient
                Socket clientSocket = serverSocket.accept();
                System.out.println("Nuovo client connesso: " + clientSocket.getInetAddress());
                try {
                    // Affida il client a un thread maggiordomo indipendente
                    new ServerOneClient(clientSocket);
                } catch (IOException e) {
                    System.out.println("Errore nella creazione del thread dedicato: " + e.getMessage());
                }
            }
        } catch (IOException e) {
            System.out.println("Errore di porta: " + e.getMessage());
        }
    }

    /**
     * Punto di ingresso dell'applicazione server. Crea un'istanza di MultiServer
     * in ascolto sulla porta 8080.
     * 
     * @param args argomenti passati da riga di comando (non utilizzati)
     */
    public static void main(String[] args) {
        new MultiServer(8080);
    }
}