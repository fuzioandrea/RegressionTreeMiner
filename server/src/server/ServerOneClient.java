package server;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;

import data.Data;
import data.TrainingDataException;
import tree.RegressionTree;
import tree.UnknownValueException;

/**
 * La classe ServerOneClient estende Thread e rappresenta il "maggiordomo" 
 * dedicato alla gestione della singola connessione con un client.
 * Riceve i comandi, esegue le operazioni sull'albero di regressione e 
 * restituisce i risultati tramite i flussi di input/output.
 */
public class ServerOneClient extends Thread {
	
    /** Il socket per la comunicazione di rete con il client. */
    private Socket socket;
    
    /** Flusso di input per ricevere oggetti dal client. */
    private ObjectInputStream in;
    
    /** Flusso di output per inviare oggetti al client. */
    private ObjectOutputStream out;
    
    /** L'albero di regressione gestito per questo client. */
    private RegressionTree tree;

    /**
     * Inizializza il thread per il client connesso, preparando gli stream di 
     * comunicazione e avviando immediatamente la sua esecuzione.
     * 
     * @param s il socket associato al client connesso
     * @throws IOException se si verifica un errore durante la creazione degli stream
     */
    public ServerOneClient(Socket s) throws IOException {
        this.socket = s;
        in = new ObjectInputStream(s.getInputStream());
        out = new ObjectOutputStream(s.getOutputStream());
        start(); // Avvia automaticamente il Thread eseguendo il metodo run()
    }

    /**
     * Sovrascrive il metodo run() della classe Thread.
     * Mantiene il server in ascolto continuo dei comandi inviati dal client e 
     * gestisce le diverse fasi del protocollo di comunicazione:
     * <ul>
     * <li>0: Apprendimento dell'albero dal database.</li>
     * <li>1: Induzione e salvataggio dell'albero su file.</li>
     * <li>2: Caricamento dell'albero da un archivio (file .dmp).</li>
     * <li>3: Fase di predizione in cui il client naviga l'albero.</li>
     * </ul>
     */
    @Override
    public void run() {
        try {
            while (true) {
                // Resta in ascolto del comando inviato dal client
                int command = (Integer) in.readObject();
                
                if (command == 0) { // Apprendimento dal Database
                    String tableName = (String) in.readObject();
                    try {
                        Data trainingSet = new Data(tableName);
                        out.writeObject("OK");
                        
                        // Aspetta il comando successivo (1) per avviare l'induzione dell'albero
                        command = (Integer) in.readObject();
                        if (command == 1) { 
                            tree = new RegressionTree(trainingSet);
                            tree.salva(tableName + ".dmp"); // Salva l'albero su file locale
                            out.writeObject("OK");
                        }
                    } catch (TrainingDataException | IOException e) {
                        out.writeObject(e.getMessage());
                    }
                } 
                else if (command == 2) { // Caricamento dell'albero da archivio (.dmp)
                    String tableName = (String) in.readObject();
                    try {
                        tree = RegressionTree.carica(tableName + ".dmp");
                        out.writeObject("OK");
                    } catch (IOException | ClassNotFoundException e) {
                        out.writeObject(e.getMessage());
                    }
                } 
                else if (command == 3) { // Fase di Predizione guidata
                    try {
                        tree.predictClass(in, out);
                    } catch (UnknownValueException e) {
                        out.writeObject(e.getMessage());
                    }
                }
            }
        } catch (IOException | ClassNotFoundException e) {
            System.out.println("Client disconnesso o sessione terminata.");
        }
    }
}