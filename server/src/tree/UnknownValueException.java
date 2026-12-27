package tree;

/**
 * Eccezione personalizzata per gestire l'inserimento da tastiera di valori 
 * che non corrispondono a nessun ramo di split valido.
 */
public class UnknownValueException extends Exception {

	/**
	 * Costruttore con messaggio di dettaglio.
	 * 
	 * @param message Il messaggio che avvisa l'utente del range di valori accettati (es. "The answer should be an integer between 0 and 3!").
	 */
	public UnknownValueException(String message) {
		super(message);
	}
}