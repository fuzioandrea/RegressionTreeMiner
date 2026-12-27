package map7Client;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.InetAddress;
import java.net.Socket;
import java.net.UnknownHostException;

import utility.Keyboard;

/**
 * Classe principale che rappresenta il lato Client dell'applicazione.
 * Si occupa di instaurare una connessione via Socket col Server, fornire 
 * all'utente l'interfaccia a riga di comando per scegliere se addestrare 
 * un nuovo albero o caricarne uno, e gestire l'interazione per le predizioni.
 */
public class MainTest {

	/**
	 * Punto di ingresso dell'applicazione Client.
	 * 
	 * @param args Argomenti da riga di comando. Se presenti, il primo rappresenta 
	 *             l'indirizzo IP del server e il secondo la porta. 
	 *             In assenza di parametri, il fallback utilizza "127.0.0.1" (localhost) e porta 8080.
	 */
	public static void main(String[] args){
		
		// Fallback automatico: se non passi parametri, usa localhost e porta 8080
		String ip = args.length > 0 ? args[0] : "127.0.0.1";
		int port = args.length > 1 ? Integer.parseInt(args[1]) : 8080;
		
		InetAddress addr;
		try {
			addr = InetAddress.getByName(ip);
		} catch (UnknownHostException e) {
			System.out.println(e.toString());
			return;
		}
		Socket socket = null;
		ObjectOutputStream out = null;
		ObjectInputStream in = null;
		
		try {
			socket = new Socket(ip, port);
			System.out.println(socket);		
			out = new ObjectOutputStream(socket.getOutputStream());
			in = new ObjectInputStream(socket.getInputStream());	
			
		} catch (IOException e) {
			System.out.println(e.toString());
			return;
		}

		String answer = "";
		int decision = 0;
		
		do {
			System.out.println("Learn Regression Tree from data [1]");
			System.out.println("Load Regression Tree from archive [2]");
			decision = Keyboard.readInt();
		} while(!(decision == 1) && !(decision == 2));
		
		String tableName = "";
		System.out.println("File name (table name nel DB o file locale):");
		tableName = Keyboard.readString();
		
		try {
			if(decision == 1) {
				System.out.println("Starting data acquisition phase!");
				
				// Invia 0 per dire al server di leggere dal database
				out.writeObject(0);
				out.writeObject(tableName);
				answer = in.readObject().toString();
				
				if(!answer.equals("OK")){
					System.out.println(answer);
					return;
				}
			
				System.out.println("Starting learning phase!");
				// Invia 1 per dire al server di generare e salvare l'albero
				out.writeObject(1);
			} else {
				// Invia 2 per dire al server di caricare il file .dmp
				out.writeObject(2);
				out.writeObject(tableName);
			}
			
			answer = in.readObject().toString();
			if(!answer.equals("OK")){
				System.out.println(answer);
				return;
			}
			
			char risp = 'y';
			
			do {
				// Invia 3 per avviare la fase di predizione
				out.writeObject(3);
				
				System.out.println("Starting prediction phase!");
				answer = in.readObject().toString();
			
				// Ciclo di navigazione dell'albero guidato dal server
				while(answer.equals("QUERY")){
					// Il server chiede all'utente una scelta tra le opzioni disponibili
					answer = in.readObject().toString();
					System.out.println(answer);
					
					int path = Keyboard.readInt();
					out.writeObject(path);
					
					answer = in.readObject().toString();
				}
			
				if(answer.equals("OK")) { 
					// Lettura e stampa della classe predetta (foglia raggiunta)
					answer = in.readObject().toString();
					System.out.println("Predicted class: " + answer);
				} else {
					// Stampa il messaggio di errore (es. UnknownValueException convertita in stringa)
					System.out.println(answer);
				}
				
				System.out.println("Would you repeat ? (y/n)");
				risp = Keyboard.readChar();
					
			} while (Character.toUpperCase(risp) == 'Y');
			
		} catch(IOException | ClassNotFoundException e){
			System.out.println(e.toString());
		}
	}
}