package database;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * Modella una transazione letta dalla base di dati.
 * Rappresenta una singola tupla/riga (esempio) come una lista di valori.
 */
public class Example implements Comparable<Example>, Iterable<Object> {
	
	/** Lista dei valori (attributi) che compongono l'esempio. */
	private List<Object> example = new ArrayList<Object>();

	/**
	 * Aggiunge un nuovo valore all'esempio.
	 * 
	 * @param o il valore da aggiungere all'esempio
	 */
	public void add(Object o) {
		example.add(o);
	}
	
	/**
	 * Recupera un valore dell'esempio dato il suo indice.
	 * 
	 * @param i l'indice del valore da recuperare
	 * @return l'oggetto nella posizione specificata
	 */
	public Object get(int i) {
		return example.get(i);
	}
	
	/**
	 * Confronta questo esempio con un altro esempio iterando sui rispettivi valori.
	 * 
	 * @param ex l'esempio con cui effettuare il confronto
	 * @return un intero negativo, zero o positivo se questo esempio è rispettivamente 
	 *         minore, uguale o maggiore dell'esempio specificato
	 */
	@SuppressWarnings({"rawtypes", "unchecked"})
	public int compareTo(Example ex) {
		int i = 0;
		for(Object o : ex.example) {
			if(!o.equals(this.example.get(i)))
				return ((Comparable)o).compareTo(example.get(i));
			i++;
		}
		return 0;
	}
	
	/**
	 * Restituisce una rappresentazione testuale dell'esempio.
	 * 
	 * @return una stringa contenente i valori dell'esempio separati da spazio
	 */
	@Override
	public String toString() {
		String str = "";
		for(Object o : example)
			str += o.toString() + " ";
		return str;
	}

	/**
	 * Restituisce un iteratore sugli elementi di questo esempio.
	 * 
	 * @return un Iterator sugli oggetti contenuti nell'esempio
	 */
	@Override
	public Iterator<Object> iterator() {
		// ATTENZIONE: Questo metodo restituisce null. 
		// È consigliabile implementarlo restituendo example.iterator();
		return null; 
	}
}