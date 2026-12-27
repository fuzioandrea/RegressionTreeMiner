package tree;

import java.util.ArrayList;
import java.util.List;
import data.Attribute;
import data.ContinuousAttribute;
import data.Data;

/**
 * Modella un nodo di split per attributi continui (numerici).
 * Gestisce i tagli binari (minore-uguale / maggiore) della matrice.
 */
public class ContinuousNode extends SplitNode {

    /**
     * Costruttore: richiama il padre per impostare lo split, calcolare 
     * la varianza e preparare i rami.
     * 
     * @param trainingSet Il dataset di addestramento.
     * @param beginExampleIndex Indice iniziale del blocco dati.
     * @param endExampleIndex Indice finale del blocco dati.
     * @param attribute L'attributo continuo su cui basare il nodo.
     */
    public ContinuousNode(Data trainingSet, int beginExampleIndex, int endExampleIndex, ContinuousAttribute attribute) {
        super(trainingSet, beginExampleIndex, endExampleIndex, attribute);
    }

    /**
     * Calcola il punto di taglio numerico (split) che minimizza la varianza 
     * e genera i due rami binari (&lt;= e &gt;).
     * 
     * @param trainingSet Il dataset.
     * @param beginExampleIndex Indice di inizio.
     * @param endExampleIndex Indice di fine.
     * @param attribute L'attributo di riferimento.
     */
    @Override
    void setSplitInfo(Data trainingSet, int beginExampleIndex, int endExampleIndex, Attribute attribute) {
        Double currentSplitValue = (Double) trainingSet.getExplanatoryValue(beginExampleIndex, attribute.getIndex());
        double bestInfoVariance = 0;
        List<SplitInfo> bestMapSplit = null;
        
        for (int i = beginExampleIndex + 1; i <= endExampleIndex; i++) {
            Double value = (Double) trainingSet.getExplanatoryValue(i, attribute.getIndex());
            if (value.doubleValue() != currentSplitValue.doubleValue()) {
                double localVariance = new LeafNode(trainingSet, beginExampleIndex, i - 1).getVariance();
                double candidateSplitVariance = localVariance;
                localVariance = new LeafNode(trainingSet, i, endExampleIndex).getVariance();
                candidateSplitVariance += localVariance;
                
                if (bestMapSplit == null) {
                    bestMapSplit = new ArrayList<SplitInfo>();
                    // Uso del nuovo costruttore a 5 parametri per passare "<=" e ">"
                    bestMapSplit.add(new SplitInfo(currentSplitValue, beginExampleIndex, i - 1, 0, "<="));
                    bestMapSplit.add(new SplitInfo(currentSplitValue, i, endExampleIndex, 1, ">"));
                    bestInfoVariance = candidateSplitVariance;
                } else {        
                    if (candidateSplitVariance < bestInfoVariance) {
                        bestInfoVariance = candidateSplitVariance;
                        bestMapSplit.set(0, new SplitInfo(currentSplitValue, beginExampleIndex, i - 1, 0, "<="));
                        bestMapSplit.set(1, new SplitInfo(currentSplitValue, i, endExampleIndex, 1, ">"));
                    }
                }
                currentSplitValue = value;
            }
        }
        mapSplit = bestMapSplit;
        
        // Rimuove rami inutili o vuoti
        if ((mapSplit.get(1).getBeginindex() == mapSplit.get(1).getEndIndex())) {
            mapSplit.remove(1);
        }
    }

    /**
     * Verifica a quale ramo binario dell'albero appartiene il valore passato in input.
     * 
     * @param value Il valore numerico da testare.
     * @return 0 se il valore è &lt;= alla soglia, 1 se è &gt; alla soglia.
     */
    @Override
    int testCondition(Object value) {
        Double v = (Double) value;
        SplitInfo info = mapSplit.get(0);
        if (v <= (Double) info.getSplitValue()) {
            return 0;
        } else {
            return 1;
        }
    }

    @Override
    public String toString() {
        String v = "CONTINUOUS SPLIT: attribute=" + getAttribute().getName() + " Nodo: " + super.toString() + " Split Variance: " + getVariance() + "\n";
        for (int i = 0; i < mapSplit.size(); i++) {
            v += "\t" + mapSplit.get(i) + "\n";
        }
        return v;
    }
}