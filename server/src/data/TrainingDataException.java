package data;

/**
 * Eccezione personalizzata per gestire i casi in cui il training set
 * non sia presente, sia illeggibile o presenti uno schema non valido.
 */
public class TrainingDataException extends Exception {

	/**
	 * Costruttore con messaggio di dettaglio.
	 * 
	 * @param message Il messaggio stringa che descrive la natura dell'errore (es. "Errore nello schema").
	 */
	public TrainingDataException(String message) {
		super(message);
	}

	/**
	 * Costruttore utile per incapsulare altre eccezioni di sistema.
	 * 
	 * @param cause L'eccezione originale di sistema che ha scatenato l'errore (es. FileNotFoundException).
	 */
	public TrainingDataException(Throwable cause) {
		super(cause);
	}
}