package database;

/**
 * Eccezione personalizzata lanciata quando il ResultSet restituito 
 * da una query al database non contiene alcun record.
 */
public class EmptySetException extends Exception {
    
	/**
	 * Costruisce un'eccezione EmptySetException con un messaggio predefinito.
	 */
    public EmptySetException() {
        super("Il ResultSet restituito dal database è vuoto!");
    }
}