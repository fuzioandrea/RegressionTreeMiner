package tree;

import data.Attribute;
import data.Data;
import data.DiscreteAttribute;

/**
 * Modella un nodo di split per attributi discreti (categorici).
 * Genera un ramo figlio per ogni valore distinto assunto dall'attributo.
 */
public class DiscreteNode extends SplitNode {

	/**
	 * Costruttore. Richiama il costruttore della superclasse per inizializzare il nodo
	 * e definire le regole di split in base ai valori discreti dell'attributo.
	 * 
	 * @param trainingSet Il dataset di addestramento.
	 * @param beginExampleIndex L'indice iniziale del blocco di esempi.
	 * @param endExampleIndex L'indice finale del blocco di esempi.
	 * @param attribute L'attributo discreto testato nel nodo.
	 */
	public DiscreteNode(Data trainingSet, int beginExampleIndex, int endExampleIndex, DiscreteAttribute attribute) {
		super(trainingSet, beginExampleIndex, endExampleIndex, attribute);
	}

	/**
	 * Genera le informazioni di split (i rami del nodo) iterando sui possibili
	 * valori discreti assunti dall'attributo. 
	 * 
	 * @param trainingSet Il dataset su cui effettuare lo split.
	 * @param beginExampleIndex L'indice di partenza.
	 * @param endExampleIndex L'indice finale.
	 * @param attribute L'attributo discreto di riferimento.
	 */
	@Override
	void setSplitInfo(Data trainingSet, int beginExampleIndex, int endExampleIndex, Attribute attribute) {
		DiscreteAttribute discreteAttr = (DiscreteAttribute) attribute;
		int currentBegin = beginExampleIndex;
		int childId = 0;

		// Sfruttiamo il for-each grazie al file della prof! (Es. 4)
		for (String v : discreteAttr) {
			int currentEnd = currentBegin;
			
			while (currentEnd <= endExampleIndex && trainingSet.getExplanatoryValue(currentEnd, attribute.getIndex()).equals(v)) {
				currentEnd++;
			}
			
			if (currentEnd > currentBegin) {
				// mapSplit ora è un ArrayList, usiamo .add()
				mapSplit.add(new SplitInfo(v, currentBegin, currentEnd - 1, childId));
				childId++;
				currentBegin = currentEnd;
			}
		}
	}

	/**
	 * Verifica a quale ramo del nodo appartiene un determinato valore in base
	 * all'attributo discreto di test.
	 * 
	 * @param value Il valore discreto assunto dall'attributo per una specifica transazione.
	 * @return L'indice del ramo (figlio) corrispondente, o -1 se non trovato.
	 */
	@Override
	int testCondition(Object value) {
		for (int i = 0; i < mapSplit.size(); i++) {
			if (mapSplit.get(i).getSplitValue().equals(value)) {
				return i;
			}
		}
		return -1;
	}
}