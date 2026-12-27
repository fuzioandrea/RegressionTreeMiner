package utility;

import java.io.*;
import java.util.*;

/**
 * Facilita l'input da tastiera astraendo i dettagli sul parsing, 
 * le conversioni di tipo e la gestione delle eccezioni.
 * Basato sul codice originale di Lewis and Loftus.
 */
public class Keyboard {
	
	// ************* Sezione Gestione Errori **************************

	private static boolean printErrors = true;
	private static int errorCount = 0;

	/**
	 * Restituisce il conteggio attuale degli errori di input.
	 * 
	 * @return Il numero di errori riscontrati.
	 */
	public static int getErrorCount() {
		return errorCount;
	}

	/**
	 * Azzera il conteggio attuale degli errori.
	 * 
	 * @param count Parametro (non utilizzato) mantenuto per compatibilità della firma.
	 */
	public static void resetErrorCount(int count) {
		errorCount = 0;
	}

	/**
	 * Restituisce un booleano che indica se gli errori di input 
	 * vengono attualmente stampati sullo standard output.
	 * 
	 * @return true se la stampa degli errori è attiva, false altrimenti.
	 */
	public static boolean getPrintErrors() {
		return printErrors;
	}

	/**
	 * Imposta un booleano che indica se gli errori di input 
	 * devono essere stampati sullo standard output.
	 * 
	 * @param flag true per attivare la stampa, false per disattivarla.
	 */
	public static void setPrintErrors(boolean flag) {
		printErrors = flag;
	}

	/**
	 * Incrementa il conteggio degli errori e stampa il messaggio d'errore se appropriato.
	 * 
	 * @param str Il messaggio di errore da stampare.
	 */
	private static void error(String str) {
		errorCount++;
		if (printErrors)
			System.out.println(str);
	}

	// ************* Sezione Flusso di Input Tokenizzato ******************

	private static String current_token = null;
	private static StringTokenizer reader;
	private static BufferedReader in = new BufferedReader(new InputStreamReader(System.in));

	/**
	 * Ottiene il prossimo token di input, assumendo che possa trovarsi 
	 * nelle righe di input successive.
	 * 
	 * @return Il token letto.
	 */
	private static String getNextToken() {
		return getNextToken(true);
	}

	/**
	 * Ottiene il prossimo token di input, che potrebbe essere già stato letto.
	 * 
	 * @param skip true se deve ignorare i delimitatori e passare alle righe successive.
	 * @return Il token letto.
	 */
	private static String getNextToken(boolean skip) {
		String token;

		if (current_token == null)
			token = getNextInputToken(skip);
		else {
			token = current_token;
			current_token = null;
		}

		return token;
	}

	/**
	 * Ottiene il prossimo token dall'input, che può provenire dalla riga 
	 * corrente o da una successiva.
	 * 
	 * @param skip Determina se le righe successive devono essere ispezionate.
	 * @return Il token estratto o null se non ce ne sono più.
	 */
	private static String getNextInputToken(boolean skip) {
		final String delimiters = " \t\n\r\f";
		String token = null;

		try {
			if (reader == null)
				reader = new StringTokenizer(in.readLine(), delimiters, true);

			while (token == null || ((delimiters.indexOf(token) >= 0) && skip)) {
				while (!reader.hasMoreTokens())
					reader = new StringTokenizer(in.readLine(), delimiters, true);

				token = reader.nextToken();
			}
		} catch (Exception exception) {
			token = null;
		}

		return token;
	}

	/**
	 * Restituisce true se non ci sono più token da leggere sulla riga di input corrente.
	 * 
	 * @return true se è stata raggiunta la fine della riga, false altrimenti.
	 */
	public static boolean endOfLine() {
		return !reader.hasMoreTokens();
	}

	// ************* Sezione di Lettura (Lettura da tastiera) ********************

	/**
	 * Restituisce una stringa intera letta dallo standard input.
	 * 
	 * @return La stringa letta o null in caso di errore.
	 */
	public static String readString() {
		String str;

		try {
			str = getNextToken(false);
			while (!endOfLine()) {
				str = str + getNextToken(false);
			}
		} catch (Exception exception) {
			error("Error reading String data, null value returned.");
			str = null;
		}
		return str;
	}

	/**
	 * Restituisce una sottostringa delimitata da spazi (una singola parola) 
	 * letta dallo standard input.
	 * 
	 * @return La parola letta o null in caso di errore.
	 */
	public static String readWord() {
		String token;
		try {
			token = getNextToken();
		} catch (Exception exception) {
			error("Error reading String data, null value returned.");
			token = null;
		}
		return token;
	}

	/**
	 * Restituisce un booleano letto dallo standard input. 
	 * Riconosce "true" o "false" (case-insensitive).
	 * 
	 * @return Il valore booleano letto, oppure false in caso di errore.
	 */
	public static boolean readBoolean() {
		String token = getNextToken();
		boolean bool;
		try {
			if (token.toLowerCase().equals("true"))
				bool = true;
			else if (token.toLowerCase().equals("false"))
				bool = false;
			else {
				error("Error reading boolean data, false value returned.");
				bool = false;
			}
		} catch (Exception exception) {
			error("Error reading boolean data, false value returned.");
			bool = false;
		}
		return bool;
	}

	/**
	 * Restituisce un singolo carattere letto dallo standard input.
	 * 
	 * @return Il carattere letto, oppure Character.MIN_VALUE in caso di errore.
	 */
	public static char readChar() {
		String token = getNextToken(false);
		char value;
		try {
			if (token.length() > 1) {
				current_token = token.substring(1, token.length());
			} else
				current_token = null;
			value = token.charAt(0);
		} catch (Exception exception) {
			error("Error reading char data, MIN_VALUE value returned.");
			value = Character.MIN_VALUE;
		}

		return value;
	}

	/**
	 * Restituisce un intero letto dallo standard input.
	 * 
	 * @return L'intero letto, oppure Integer.MIN_VALUE in caso di errore.
	 */
	public static int readInt() {
		String token = getNextToken();
		int value;
		try {
			value = Integer.parseInt(token);
		} catch (Exception exception) {
			error("Error reading int data, MIN_VALUE value returned.");
			value = Integer.MIN_VALUE;
		}
		return value;
	}

	/**
	 * Restituisce un intero lungo (long) letto dallo standard input.
	 * 
	 * @return Il long letto, oppure Long.MIN_VALUE in caso di errore.
	 */
	public static long readLong() {
		String token = getNextToken();
		long value;
		try {
			value = Long.parseLong(token);
		} catch (Exception exception) {
			error("Error reading long data, MIN_VALUE value returned.");
			value = Long.MIN_VALUE;
		}
		return value;
	}

	/**
	 * Restituisce un float letto dallo standard input.
	 * 
	 * @return Il float letto, oppure Float.NaN in caso di errore.
	 */
	public static float readFloat() {
		String token = getNextToken();
		float value;
		try {
			value = Float.parseFloat(token);
		} catch (Exception exception) {
			error("Error reading float data, NaN value returned.");
			value = Float.NaN;
		}
		return value;
	}

	/**
	 * Restituisce un double letto dallo standard input.
	 * 
	 * @return Il double letto, oppure Double.NaN in caso di errore.
	 */
	public static double readDouble() {
		String token = getNextToken();
		double value;
		try {
			value = Double.parseDouble(token);
		} catch (Exception exception) {
			error("Error reading double data, NaN value returned.");
			value = Double.NaN;
		}
		return value;
	}
}