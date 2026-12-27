package tree;
import data.Data;

/**
 * Rappresenta un nodo fogliare che contiene il valore predetto per la regressione.
 */
public class LeafNode extends Node {
	
    /** Valore predetto (media dei valori target nel nodo). */
    private Double predictedClassValue;

    /**
     * Costruttore. Calcola il valore predetto come media matematica 
     * dei valori target (class value) per gli esempi assegnati alla foglia.
     * 
     * @param trainingSet Il dataset di addestramento.
     * @param beginExampleIndex Indice iniziale del blocco dati.
     * @param endExampleIndex Indice finale del blocco dati.
     */
    public LeafNode(Data trainingSet, int beginExampleIndex, int endExampleIndex) {
        super(trainingSet, beginExampleIndex, endExampleIndex);
        double sum = 0;
        for (int i = beginExampleIndex; i <= endExampleIndex; i++) {
            sum += trainingSet.getClassValue(i);
        }
        this.predictedClassValue = sum / ((endExampleIndex - beginExampleIndex) + 1);
    }

    /**
     * Restituisce il valore predetto calcolato per questa foglia.
     * 
     * @return Il valore predetto.
     */
    public Double getPredictedClassValue() { return predictedClassValue; }

    /**
     * Restituisce il numero di figli di questo nodo (sempre 0 per una foglia).
     * 
     * @return 0.
     */
    @Override
    public int getNumberOfChildren() { return 0; }

    @Override
    public String toString() {
        return "LEAF class=" + predictedClassValue + " Nodo: " + super.toString();
    }
}