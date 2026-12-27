package map7Client.gui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;

/**
 * Classe che rappresenta l'interfaccia grafica (GUI) del Client.
 * Gestisce l'interazione con l'utente, l'acquisizione dei parametri 
 * di connessione e la comunicazione con il Server.
 * Utilizza {@link SwingWorker} per gestire le comunicazioni di rete 
 * in background senza bloccare il thread grafico (Event Dispatch Thread).
 */
public class MainGUI extends JFrame {

    // --- COLORI DELLA UI ---
    private final Color COLOR_PRIMARY = new Color(41, 128, 185); 
    private final Color COLOR_PRIMARY_HOVER = new Color(52, 152, 219); 
    private final Color COLOR_BG = Color.WHITE;
    private final Color COLOR_TEXT = new Color(50, 50, 50);

    // Componenti Schermata 1
    private JTextField ipField;
    private JTextField portField;
    private JButton connectButton;
    private JPanel mainPanel;

    // Strumenti di Rete
    private Socket socket;
    private ObjectOutputStream out;
    private ObjectInputStream in;

    // Componenti Schermata 2
    private JRadioButton dbRadio;
    private JRadioButton fileRadio;
    private JTextField nameField;
    private JButton eseguiButton;

    // Componenti Schermata 3
    private JTextArea areaTesto;
    private JTextField inputRisposta;
    private JButton inviaRispostaBtn;
    private boolean faseRipeti = false;

    /**
     * Costruttore della classe MainGUI.
     * Inizializza il frame principale, applica il LookAndFeel di sistema
     * per uniformare la grafica all'OS e mostra la schermata iniziale di connessione.
     */
    public MainGUI() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }

        setTitle("Data Miner - Client Esteso");
        setSize(500, 450); 
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null); 

        mainPanel = new JPanel(new GridBagLayout());
        mainPanel.setBackground(COLOR_BG);
        mainPanel.setBorder(new EmptyBorder(20, 30, 20, 30));
        
        mostraPannelloConnessione();
        
        add(mainPanel);
    }

    // =========================================
    // METODI DI STILE (Design)
    // =========================================
    
    /**
     * Applica uno stile grafico moderno e flat ai pulsanti.
     * Disattiva gli effetti predefiniti del sistema operativo e aggiunge 
     * un effetto visivo (hover) al passaggio del mouse.
     * 
     * @param btn Il pulsante (JButton) da stilizzare
     */
    private void styleButton(JButton btn) {
        btn.setBackground(COLOR_PRIMARY);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));

        btn.setContentAreaFilled(false);
        btn.setOpaque(true);

        btn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                if(btn.isEnabled()) btn.setBackground(COLOR_PRIMARY_HOVER);
            }
            @Override
            public void mouseExited(MouseEvent e) {
                if(btn.isEnabled()) btn.setBackground(COLOR_PRIMARY);
            }
        });
    }

    /**
     * Applica un design pulito ai campi di inserimento testo, aggiungendo padding interno.
     * 
     * @param tf Il campo di testo (JTextField) da stilizzare
     */
    private void styleTextField(JTextField tf) {
        tf.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        tf.setForeground(COLOR_TEXT);
        tf.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200)),
            BorderFactory.createEmptyBorder(8, 10, 8, 10)
        ));
    }

    /**
     * Formatta i componenti testuali con la dimensione e lo stile specificato.
     * 
     * @param lbl Il componente testuale (es. JLabel o JRadioButton)
     * @param size La dimensione del font
     * @param isBold True per applicare il grassetto, false altrimenti
     */
    private void styleLabel(JComponent lbl, int size, boolean isBold) {
        lbl.setFont(new Font("Segoe UI", isBold ? Font.BOLD : Font.PLAIN, size));
        lbl.setForeground(COLOR_TEXT);
    }

    // =========================================
    // SCHERMATA 1: CONNESSIONE
    // =========================================
    
    /**
     * Costruisce e visualizza il pannello iniziale per la configurazione del server.
     * Richiede all'utente l'inserimento dell'Indirizzo IP e della Porta di rete.
     */
    private void mostraPannelloConnessione() {
        mainPanel.removeAll(); 
        mainPanel.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10); 
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel iconLabel = new JLabel("🔌", SwingConstants.CENTER);
        iconLabel.setFont(new Font("Segoe UI", Font.PLAIN, 40));
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        mainPanel.add(iconLabel, gbc);

        JLabel titleLabel = new JLabel("Connessione al Server", SwingConstants.CENTER);
        styleLabel(titleLabel, 20, true);
        gbc.gridy = 1; 
        mainPanel.add(titleLabel, gbc);

        gbc.gridwidth = 1; gbc.gridy = 2; gbc.gridx = 0;
        JLabel ipLabel = new JLabel("Indirizzo IP:");
        styleLabel(ipLabel, 14, false);
        mainPanel.add(ipLabel, gbc);

        ipField = new JTextField("127.0.0.1", 15); 
        styleTextField(ipField);
        gbc.gridx = 1;
        mainPanel.add(ipField, gbc);

        gbc.gridy = 3; gbc.gridx = 0;
        JLabel portLabel = new JLabel("Porta:");
        styleLabel(portLabel, 14, false);
        mainPanel.add(portLabel, gbc);

        portField = new JTextField("8080", 15); 
        styleTextField(portField);
        gbc.gridx = 1;
        mainPanel.add(portField, gbc);

        connectButton = new JButton("Connetti");
        styleButton(connectButton);
        gbc.gridy = 4; gbc.gridx = 0; gbc.gridwidth = 2; 
        gbc.insets = new Insets(30, 10, 10, 10); 
        mainPanel.add(connectButton, gbc);

        connectButton.addActionListener(e -> gestisciConnessione());
        
        mainPanel.revalidate();
        mainPanel.repaint();
    }

    /**
     * Legge i dati inseriti dall'utente e tenta di instaurare una connessione 
     * Socket con il Server. Gestisce le eccezioni in caso di porta non valida 
     * o server irraggiungibile. In caso di successo, passa alla schermata del menu.
     */
    private void gestisciConnessione() {
        String ip = ipField.getText();
        String portString = portField.getText();

        try {
            int port = Integer.parseInt(portString); 
            socket = new Socket(ip, port);
            out = new ObjectOutputStream(socket.getOutputStream());
            in = new ObjectInputStream(socket.getInputStream());
            
            mostraPannelloMenu();

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "La porta deve essere un numero valido!", "Errore", JOptionPane.ERROR_MESSAGE);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Impossibile connettersi al server.\nAssicurati che sia acceso.", "Errore", JOptionPane.ERROR_MESSAGE);
        }
    }

    // =========================================
    // SCHERMATA 2: MENU AZIONI
    // =========================================
    
    /**
     * Costruisce e visualizza il pannello del menu principale.
     * Permette all'utente di scegliere, tramite RadioButton, se apprendere un nuovo
     * albero da un database oppure caricarne uno serializzato da un file.
     */
    private void mostraPannelloMenu() {
        mainPanel.removeAll();
        mainPanel.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10); 
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel iconLabel = new JLabel("⚙️", SwingConstants.CENTER);
        iconLabel.setFont(new Font("Segoe UI", Font.PLAIN, 40));
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        mainPanel.add(iconLabel, gbc);

        JLabel titleLabel = new JLabel("Configurazione Albero", SwingConstants.CENTER);
        styleLabel(titleLabel, 20, true);
        gbc.gridy = 1; 
        mainPanel.add(titleLabel, gbc);

        dbRadio = new JRadioButton("Apprendi da Database");
        fileRadio = new JRadioButton("Carica da File");
        dbRadio.setBackground(COLOR_BG);
        fileRadio.setBackground(COLOR_BG);
        styleLabel(dbRadio, 14, false);
        styleLabel(fileRadio, 14, false);
        dbRadio.setSelected(true); 

        ButtonGroup group = new ButtonGroup();
        group.add(dbRadio);
        group.add(fileRadio);

        gbc.gridwidth = 1;
        gbc.gridy = 2; gbc.gridx = 0;
        mainPanel.add(dbRadio, gbc);
        
        gbc.gridy = 2; gbc.gridx = 1;
        mainPanel.add(fileRadio, gbc);

        gbc.gridy = 3; gbc.gridx = 0;
        JLabel nameLabel = new JLabel("Nome Tabella/File:");
        styleLabel(nameLabel, 14, false);
        mainPanel.add(nameLabel, gbc);

        nameField = new JTextField(15);
        styleTextField(nameField);
        gbc.gridy = 3; gbc.gridx = 1;
        mainPanel.add(nameField, gbc);

        eseguiButton = new JButton("Avvia Elaborazione");
        styleButton(eseguiButton);
        gbc.gridy = 4; gbc.gridx = 0; gbc.gridwidth = 2;
        gbc.insets = new Insets(30, 10, 10, 10);
        mainPanel.add(eseguiButton, gbc);

        eseguiButton.addActionListener(e -> avviaApprendimento());
        
        mainPanel.revalidate();
        mainPanel.repaint();
    }

    /**
     * Avvia la fase di apprendimento o di caricamento inviando i comandi al server.
     * Utilizza un thread asincrono per non congelare la grafica durante l'elaborazione.
     * Comunica con il protocollo stabilito (0 -> DB, 1 -> Generazione, 2 -> File).
     */
    private void avviaApprendimento() {
        String nomeTarget = nameField.getText().trim();
        if (nomeTarget.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Inserisci un nome valido!", "Attenzione", JOptionPane.WARNING_MESSAGE);
            return;
        }

        boolean isDb = dbRadio.isSelected();
        eseguiButton.setEnabled(false);
        eseguiButton.setBackground(Color.GRAY);
        eseguiButton.setText("Elaborazione in corso...");

        SwingWorker<String, Void> worker = new SwingWorker<String, Void>() {
            @Override
            protected String doInBackground() throws Exception {
                if (isDb) {
                    out.writeObject(0); 
                    out.writeObject(nomeTarget);
                    String risposta = (String) in.readObject();
                    if (!risposta.equals("OK")) return risposta; 
                    out.writeObject(1); 
                    return (String) in.readObject();
                } else {
                    out.writeObject(2);
                    out.writeObject(nomeTarget);
                    return (String) in.readObject();
                }
            }

            @Override
            protected void done() {
                try {
                    String rispostaServer = get();
                    if (rispostaServer.equals("OK")) {
                        mostraPannelloPredizione(); 
                    } else {
                        eseguiButton.setEnabled(true);
                        styleButton(eseguiButton);
                        eseguiButton.setText("Avvia Elaborazione");
                        JOptionPane.showMessageDialog(MainGUI.this, rispostaServer, "Errore dal Server", JOptionPane.ERROR_MESSAGE);
                    }
                } catch (Exception ex) {
                    eseguiButton.setEnabled(true);
                    styleButton(eseguiButton);
                    eseguiButton.setText("Avvia Elaborazione");
                    JOptionPane.showMessageDialog(MainGUI.this, "Errore di comunicazione col Server.", "Errore Grave", JOptionPane.ERROR_MESSAGE);
                }
            }
        };
        worker.execute();
    }

    // =========================================
    // SCHERMATA 3: PREDIZIONE (Terminale Dark)
    // =========================================
    
    /**
     * Costruisce e visualizza il pannello dedicato alla fase di predizione.
     * Utilizza una JTextArea configurata in Dark Mode per simulare un terminale
     * professionale e un pannello inferiore per inserire i dati richiesti.
     */
    private void mostraPannelloPredizione() {
        mainPanel.removeAll();
        mainPanel.setLayout(new BorderLayout(10, 10)); 
        mainPanel.setBorder(new EmptyBorder(10, 10, 10, 10));

        areaTesto = new JTextArea();
        areaTesto.setEditable(false);
        areaTesto.setBackground(new Color(30, 30, 30)); 
        areaTesto.setForeground(new Color(230, 230, 230)); 
        areaTesto.setFont(new Font("Consolas", Font.PLAIN, 15)); 
        areaTesto.setMargin(new Insets(15, 15, 15, 15)); 
        areaTesto.setCaretColor(Color.WHITE);
        
        JScrollPane scrollPane = new JScrollPane(areaTesto);
        scrollPane.setBorder(BorderFactory.createLineBorder(COLOR_PRIMARY, 2)); 
        mainPanel.add(scrollPane, BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel(new BorderLayout(10, 0));
        bottomPanel.setBackground(COLOR_BG);
        bottomPanel.setBorder(new EmptyBorder(10, 0, 0, 0));
        
        inputRisposta = new JTextField();
        styleTextField(inputRisposta);
        
        inviaRispostaBtn = new JButton("Invia Risposta");
        styleButton(inviaRispostaBtn);
        
        JLabel promptLabel = new JLabel(" Input: ");
        styleLabel(promptLabel, 14, true);

        bottomPanel.add(promptLabel, BorderLayout.WEST);
        bottomPanel.add(inputRisposta, BorderLayout.CENTER);
        bottomPanel.add(inviaRispostaBtn, BorderLayout.EAST);
        
        mainPanel.add(bottomPanel, BorderLayout.SOUTH);

        inviaRispostaBtn.addActionListener(e -> inviaRispostaAlServer());
        inputRisposta.addActionListener(e -> inviaRispostaAlServer());

        mainPanel.revalidate();
        mainPanel.repaint();

        areaTesto.append(">>> INIZIALIZZAZIONE MODULO DI PREDIZIONE...\n");
        avviaFasePredizione();
    }

    /**
     * Invia al server il comando iniziale per avviare il processo di predizione.
     * L'invio del comando (3) avviene in un thread separato.
     */
    private void avviaFasePredizione() {
        faseRipeti = false;
        inputRisposta.setEnabled(false); 
        
        SwingWorker<Void, Void> worker = new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                out.writeObject(3); 
                return null;
            }
            @Override
            protected void done() {
                richiediProssimoPasso();
            }
        };
        worker.execute();
    }

    /**
     * Si mette in ascolto asincrono dei messaggi inviati dal Server.
     * Analizza lo stato ricevuto ("QUERY", "OK" o eccezioni) e stampa a video 
     * le relative richieste, abilitando l'input utente quando necessario.
     */
    private void richiediProssimoPasso() {
        SwingWorker<Void, Void> worker = new SwingWorker<Void, Void>() {
            String stato;
            String contenuto;

            @Override
            protected Void doInBackground() throws Exception {
                stato = in.readObject().toString(); 
                
                if (stato.equals("QUERY")) {
                    contenuto = in.readObject().toString(); 
                } else if (stato.equals("OK")) {
                    contenuto = in.readObject().toString(); 
                } else {
                    contenuto = stato; 
                }
                return null;
            }

            @Override
            protected void done() {
                if (stato.equals("QUERY")) {
                    areaTesto.append("\n[Server] Seleziona un'opzione:\n" + contenuto + "\n");
                    inputRisposta.setEnabled(true);
                    inputRisposta.requestFocus();
                } else if (stato.equals("OK")) {
                    areaTesto.append("\n=====================================");
                    areaTesto.append("\n🎯 PREDIZIONE COMPLETATA: " + contenuto);
                    areaTesto.append("\n=====================================\n");
                    areaTesto.append("\nVuoi effettuare un'altra predizione? (Y/N): \n");
                    faseRipeti = true;
                    inputRisposta.setEnabled(true);
                    inputRisposta.requestFocus();
                } else {
                    areaTesto.append("\n[Errore]: " + contenuto + "\n");
                }
                
                areaTesto.setCaretPosition(areaTesto.getDocument().getLength());
            }
        };
        worker.execute();
    }

    /**
     * Prende l'input testuale inserito dall'utente e lo invia al Server.
     * Discrimina tra la risposta logica Y/N per il ciclo di ripetizione e 
     * la risposta numerica per la discesa lungo i rami dell'albero.
     */
    private void inviaRispostaAlServer() {
        String testo = inputRisposta.getText().trim();
        if (testo.isEmpty()) return;

        areaTesto.append("\n[Tu] > " + testo + "\n");
        inputRisposta.setText("");
        inputRisposta.setEnabled(false);

        if (faseRipeti) {
            if (testo.equalsIgnoreCase("y")) {
                areaTesto.setText(">>> RIAVVIO MODULO DI PREDIZIONE...\n"); 
                avviaFasePredizione(); 
            } else {
                areaTesto.append("\n[Sistema] Fine della sessione. Puoi chiudere la finestra.\n");
            }
        } else {
            SwingWorker<Void, Void> worker = new SwingWorker<Void, Void>() {
                @Override
                protected Void doInBackground() throws Exception {
                    try {
                        int scelta = Integer.parseInt(testo);
                        out.writeObject(scelta);
                    } catch (NumberFormatException ex) {
                    }
                    return null;
                }
                @Override
                protected void done() {
                    try {
                        Integer.parseInt(testo);
                        richiediProssimoPasso(); 
                    } catch (NumberFormatException ex) {
                        areaTesto.append("[Avviso] Inserisci un numero valido.\n");
                        inputRisposta.setEnabled(true);
                        inputRisposta.requestFocus();
                    }
                }
            };
            worker.execute();
        }
    }
}