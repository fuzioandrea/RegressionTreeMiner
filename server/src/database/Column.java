package database;

/**
 * La classe Column modella una colonna di una tabella del database.
 * Mantiene le informazioni relative al nome della colonna e al tipo di dato che contiene.
 */
public class Column {
	
	/** Nome della colonna. */
	private String name;
	
	/** Tipo di dato della colonna (es. "number", "string"). */
	private String type;
	
	/**
	 * Costruisce una nuova colonna con nome e tipo specificati.
	 * 
	 * @param name il nome della colonna
	 * @param type il tipo di dato della colonna
	 */
	Column(String name, String type) {
		this.name = name;
		this.type = type;
	}
	
	/**
	 * Restituisce il nome della colonna.
	 * 
	 * @return il nome della colonna
	 */
	public String getColumnName() {
		return name;
	}
	
	/**
	 * Verifica se la colonna contiene valori numerici.
	 * 
	 * @return true se il tipo della colonna è "number", false altrimenti
	 */
	public boolean isNumber() {
		return type.equals("number");
	}
	
	/**
	 * Restituisce una rappresentazione testuale della colonna.
	 * 
	 * @return una stringa nel formato "nome:tipo"
	 */
	@Override
	public String toString() {
		return name + ":" + type;
	}
}