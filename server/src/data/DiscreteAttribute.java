package data;

import java.util.Iterator;
import java.util.Set;
import java.util.TreeSet;

/**
 * Modella un attributo discreto (categorico) che può assumere un insieme 
 * finito di valori testuali. Implementa Iterable per permettere cicli for-each.
 */
public class DiscreteAttribute extends Attribute implements Iterable<String> {
    
    /** Insieme dei valori distinti dell'attributo, ordinati alfanumericamente. */
    private Set<String> values;
    
    /**
     * Costruttore: inizializza l'attributo con nome, indice e il set di valori possibili.
     * * @param name Nome dell'attributo.
     * @param index Indice dell'attributo nello schema.
     * @param values Insieme (Set) dei valori discreti.
     */
    public DiscreteAttribute(String name, int index, Set<String> values) {
        super(name, index);
        this.values = values;
    }
    
    /**
     * @return Il numero di valori distinti che l'attributo può assumere.
     */
    public int getNumberOfDistinctValues() {
        return values.size();
    }

    /**
     * Restituisce un iteratore per scorrere i valori dell'attributo.
     * * @return Un oggetto Iterator per l'insieme dei valori.
     */
    @Override
    public Iterator<String> iterator() {
        return values.iterator();
    }
}