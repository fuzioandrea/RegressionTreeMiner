package map7Client;

import javax.swing.SwingUtilities;
import map7Client.gui.MainGUI;

/**
 * Classe principale di avvio per il Client Esteso.
 * Contiene il metodo main che lancia l'interfaccia grafica.
 */
public class MainTest {

    /**
     * Entry point dell'applicazione Client.
     * Utilizza {@link SwingUtilities#invokeLater(Runnable)} per assicurarsi
     * che la GUI venga creata e aggiornata nel thread corretto per la gestione 
     * degli eventi (Event Dispatch Thread).
     * 
     * @param args Argomenti passati da riga di comando (non utilizzati nella versione GUI)
     */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                new MainGUI().setVisible(true);
            }
        });
    }
}