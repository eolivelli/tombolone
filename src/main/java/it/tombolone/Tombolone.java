package it.tombolone;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import javax.swing.UIManager;

/** Finestra principale del Tombolone, pensata per un proiettore. */
public final class Tombolone extends JFrame {

    static final Color SFONDO = new Color(0x10182B);
    static final Color CASELLA = new Color(0x1E2A44);
    static final Color CASELLA_TESTO = new Color(0x5D6B8A);
    static final Color ESTRATTO = new Color(0xFFC83D);
    static final Color ESTRATTO_TESTO = new Color(0x1A1A1A);
    static final Color ULTIMO = new Color(0xE63946);
    static final Color BIANCO = Color.WHITE;
    static final Color VERDE = new Color(0x2A9D8F);
    static final String FONT = Font.SANS_SERIF;

    private static final int DURATA_ANIMAZIONE_MS = 1200;

    private final Estrazione estrazione = new Estrazione();
    private final Random random = new Random();
    private final Tabellone tabellone;
    private final NumeroGrande numeroGrande;
    private final Sequenza sequenza;
    private final Intestazione intestazione;
    private final JButton estraiButton;
    private final JButton annullaButton;
    private Timer animazione;
    private boolean pulsa;
    private Smorfia smorfia = Smorfia.NAPOLETANA;

    public Tombolone(int ultimiN) {
        super("Tombolone");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        getContentPane().setBackground(SFONDO);
        setLayout(new BorderLayout(16, 16));
        getRootPane().setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));

        intestazione = new Intestazione();
        tabellone = new Tabellone();
        numeroGrande = new NumeroGrande();
        sequenza = new Sequenza(ultimiN);

        estraiButton = bottone("ESTRAI!", VERDE, 0.5f);
        estraiButton.addActionListener(e -> estrai());
        annullaButton = bottone("Annulla ultimo", CASELLA, 0.28f);
        annullaButton.addActionListener(e -> annulla());
        JButton nuovaButton = bottone("Nuova partita", CASELLA, 0.28f);
        nuovaButton.addActionListener(e -> nuovaPartita());

        JPanel secondari = new JPanel(new GridLayout(1, 2, 12, 0));
        secondari.setOpaque(false);
        secondari.add(annullaButton);
        secondari.add(nuovaButton);

        JPanel comandi = new JPanel(new BorderLayout(0, 12));
        comandi.setOpaque(false);
        comandi.add(estraiButton, BorderLayout.CENTER);
        comandi.add(sotto(secondari), BorderLayout.SOUTH);
        estraiButton.setPreferredSize(new Dimension(100, 130));
        secondari.setPreferredSize(new Dimension(100, 60));

        JPanel destra = new JPanel(new BorderLayout(0, 16));
        destra.setOpaque(false);
        destra.add(numeroGrande, BorderLayout.CENTER);
        destra.add(comandi, BorderLayout.SOUTH);

        JPanel centro = new JPanel(new BorderLayout(20, 0));
        centro.setOpaque(false);
        centro.add(tabellone, BorderLayout.CENTER);
        centro.add(destra, BorderLayout.EAST);
        centro.addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override
            public void componentResized(java.awt.event.ComponentEvent e) {
                destra.setPreferredSize(new Dimension((int) (centro.getWidth() * 0.32), 0));
                centro.revalidate();
            }
        });

        add(intestazione, BorderLayout.NORTH);
        add(centro, BorderLayout.CENTER);
        add(sequenza, BorderLayout.SOUTH);

        tasto(KeyEvent.VK_SPACE, "estrai", this::estrai);
        tasto(KeyEvent.VK_ENTER, "estrai", this::estrai);
        tasto(KeyEvent.VK_F11, "schermoIntero", this::schermoIntero);
        tasto(KeyEvent.VK_ESCAPE, "esciSchermoIntero", () -> {
            if (isUndecorated()) {
                schermoIntero();
            }
        });

        // Fa "pulsare" il bordo dell'ultimo numero estratto.
        new Timer(600, e -> {
            pulsa = !pulsa;
            tabellone.repaint();
        }).start();

        aggiorna();
        setMinimumSize(new Dimension(1024, 700));
        setSize(1280, 800);
        setLocationRelativeTo(null);
        setExtendedState(MAXIMIZED_BOTH);
    }

    /** Bottoni secondari e, sotto, il selettore della smorfia. */
    private JPanel sotto(JPanel secondari) {
        JComboBox<Smorfia> selettore = new JComboBox<>(Smorfia.values());
        selettore.setSelectedItem(smorfia);
        selettore.setFocusable(false); // SPAZIO deve sempre estrarre
        selettore.setFont(new Font(FONT, Font.BOLD, 20));
        selettore.addActionListener(e -> {
            smorfia = (Smorfia) selettore.getSelectedItem();
            numeroGrande.repaint();
        });
        JLabel etichetta = new JLabel("Smorfia:");
        etichetta.setFont(new Font(FONT, Font.BOLD, 20));
        etichetta.setForeground(BIANCO);

        JPanel riga = new JPanel(new BorderLayout(12, 0));
        riga.setOpaque(false);
        riga.add(etichetta, BorderLayout.WEST);
        riga.add(selettore, BorderLayout.CENTER);

        JPanel pannello = new JPanel(new BorderLayout(0, 12));
        pannello.setOpaque(false);
        pannello.add(secondari, BorderLayout.CENTER);
        pannello.add(riga, BorderLayout.SOUTH);
        return pannello;
    }

    private JButton bottone(String testo, Color colore, float scala) {
        JButton b = new JButton(testo) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = qualita(g);
                Color c = isEnabled() ? colore : colore.darker().darker();
                if (getModel().isPressed()) {
                    c = c.darker();
                } else if (getModel().isRollover() && isEnabled()) {
                    c = c.brighter();
                }
                g2.setColor(c);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 24, 24);
                g2.setColor(isEnabled() ? BIANCO : CASELLA_TESTO);
                g2.setFont(new Font(FONT, Font.BOLD, Math.max(12, (int) (getHeight() * scala))));
                disegnaCentrato(g2, getText(), getWidth() / 2, getHeight() / 2, getWidth() - 16);
            }
        };
        b.setFocusable(false); // evita che SPAZIO prema il bottone sbagliato
        b.setContentAreaFilled(false);
        b.setBorderPainted(false);
        b.setRolloverEnabled(true);
        return b;
    }

    private void tasto(int codice, String nome, Runnable azione) {
        getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(codice, 0), nome);
        getRootPane().getActionMap().put(nome, new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                azione.run();
            }
        });
    }

    private void estrai() {
        if (animazione != null || estrazione.finita()) {
            return;
        }
        estraiButton.setEnabled(false);
        annullaButton.setEnabled(false);
        long inizio = System.currentTimeMillis();
        // Animazione: numeri a caso che girano, poi il numero vero.
        animazione = new Timer(70, e -> {
            if (System.currentTimeMillis() - inizio >= DURATA_ANIMAZIONE_MS) {
                ((Timer) e.getSource()).stop();
                animazione = null;
                // Il numero viene estratto solo a fine animazione, così il tabellone non lo anticipa.
                estrazione.estrai();
                aggiorna();
            } else {
                numeroGrande.mostraRotazione(1 + random.nextInt(Estrazione.MAX));
            }
        });
        animazione.start();
    }

    private void annulla() {
        if (animazione != null || estrazione.ultimo() < 0) {
            return;
        }
        int n = estrazione.ultimo();
        int scelta = JOptionPane.showConfirmDialog(this,
                "Vuoi rimettere nel sacchetto il numero " + n + "?",
                "Annulla ultimo numero", JOptionPane.YES_NO_OPTION);
        if (scelta == JOptionPane.YES_OPTION) {
            estrazione.annullaUltimo();
            aggiorna();
        }
    }

    private void nuovaPartita() {
        if (animazione != null) {
            return;
        }
        int scelta = JOptionPane.showConfirmDialog(this,
                "Vuoi davvero iniziare una nuova partita?\nTutti i numeri estratti verranno cancellati.",
                "Nuova partita", JOptionPane.YES_NO_OPTION);
        if (scelta == JOptionPane.YES_OPTION) {
            estrazione.nuovaPartita();
            aggiorna();
        }
    }

    private void schermoIntero() {
        boolean intero = !isUndecorated();
        dispose();
        setUndecorated(intero);
        setExtendedState(MAXIMIZED_BOTH);
        setVisible(true);
    }

    private void aggiorna() {
        numeroGrande.mostra(estrazione.ultimo());
        estraiButton.setEnabled(!estrazione.finita());
        estraiButton.setText(estrazione.finita() ? "FINE!" : "ESTRAI!");
        annullaButton.setEnabled(estrazione.ultimo() > 0);
        intestazione.repaint();
        tabellone.repaint();
        sequenza.repaint();
    }

    // ---------------------------------------------------------------- disegno

    static Graphics2D qualita(Graphics g) {
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        return g2;
    }

    /** Disegna il testo centrato in (cx, cy), riducendo il font se supera la larghezza massima. */
    static void disegnaCentrato(Graphics2D g2, String testo, int cx, int cy, int larghezzaMax) {
        Font f = g2.getFont();
        FontMetrics fm = g2.getFontMetrics(f);
        while (fm.stringWidth(testo) > larghezzaMax && f.getSize() > 8) {
            f = f.deriveFont((float) f.getSize() - 1);
            fm = g2.getFontMetrics(f);
        }
        g2.setFont(f);
        g2.drawString(testo, cx - fm.stringWidth(testo) / 2, cy + (fm.getAscent() - fm.getDescent()) / 2);
    }

    /** Divide il testo in righe che stanno nella larghezza data. */
    static List<String> aCapo(String testo, FontMetrics fm, int larghezza) {
        List<String> righe = new ArrayList<>();
        StringBuilder riga = new StringBuilder();
        for (String parola : testo.split(" ")) {
            String prova = riga.isEmpty() ? parola : riga + " " + parola;
            if (fm.stringWidth(prova) > larghezza && !riga.isEmpty()) {
                righe.add(riga.toString());
                riga = new StringBuilder(parola);
            } else {
                riga = new StringBuilder(prova);
            }
        }
        if (!riga.isEmpty()) {
            righe.add(riga.toString());
        }
        return righe;
    }

    /** Titolo e contatore. */
    private final class Intestazione extends JComponent {
        Intestazione() {
            setPreferredSize(new Dimension(100, 70));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = qualita(g);
            int h = getHeight();
            g2.setFont(new Font(FONT, Font.BOLD, (int) (h * 0.8)));
            FontMetrics fm = g2.getFontMetrics();
            int y = (h + fm.getAscent() - fm.getDescent()) / 2;
            String titolo = "TOMBOLONE";
            int x = 0;
            Color[] colori = {ULTIMO, ESTRATTO, VERDE, BIANCO};
            for (int i = 0; i < titolo.length(); i++) {
                String c = String.valueOf(titolo.charAt(i));
                g2.setColor(colori[i % colori.length]);
                g2.drawString(c, x, y);
                x += fm.stringWidth(c);
            }
            g2.setFont(new Font(FONT, Font.BOLD, (int) (h * 0.45)));
            fm = g2.getFontMetrics();
            String contatore = "Numeri estratti: " + estrazione.estratti().size() + " su " + Estrazione.MAX;
            g2.setColor(BIANCO);
            g2.drawString(contatore, getWidth() - fm.stringWidth(contatore),
                    (h + fm.getAscent() - fm.getDescent()) / 2);
        }
    }

    /** Il tabellone con i 90 numeri: 9 righe da 10, separati nelle 6 cartelle tradizionali. */
    private final class Tabellone extends JComponent {
        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = qualita(g);
            int colonne = 10;
            int righe = 9;
            int spazio = Math.max(3, getWidth() / 200);
            int spazioCartella = spazio * 5;
            double w = (getWidth() - spazio * (colonne - 1) - spazioCartella) / (double) colonne;
            double h = (getHeight() - spazio * (righe - 1) - spazioCartella * 2) / (double) righe;
            Font font = new Font(FONT, Font.BOLD, (int) (Math.min(w, h) * 0.6));
            int ultimo = estrazione.ultimo();
            for (int r = 0; r < righe; r++) {
                for (int c = 0; c < colonne; c++) {
                    int n = r * colonne + c + 1;
                    int x = (int) (c * (w + spazio) + (c >= 5 ? spazioCartella - spazio : 0));
                    int y = (int) (r * (h + spazio) + (r / 3) * (spazioCartella - spazio));
                    int cw = (int) w;
                    int ch = (int) h;
                    int arco = (int) (Math.min(w, h) * 0.25);
                    Color sfondo;
                    Color testo;
                    if (n == ultimo) {
                        sfondo = ULTIMO;
                        testo = BIANCO;
                    } else if (estrazione.isEstratto(n)) {
                        sfondo = ESTRATTO;
                        testo = ESTRATTO_TESTO;
                    } else {
                        sfondo = CASELLA;
                        testo = CASELLA_TESTO;
                    }
                    g2.setColor(sfondo);
                    g2.fillRoundRect(x, y, cw, ch, arco, arco);
                    if (n == ultimo) {
                        float spessore = (float) Math.max(3, Math.min(w, h) * 0.08);
                        g2.setStroke(new BasicStroke(spessore));
                        g2.setColor(pulsa ? BIANCO : ESTRATTO);
                        int s = (int) (spessore / 2);
                        g2.drawRoundRect(x + s, y + s, cw - 2 * s, ch - 2 * s, arco, arco);
                    }
                    g2.setColor(testo);
                    g2.setFont(n == ultimo ? font.deriveFont(font.getSize() * 1.15f) : font);
                    disegnaCentrato(g2, String.valueOf(n), x + cw / 2, y + ch / 2, cw - 4);
                }
            }
        }
    }

    /** Il numero appena estratto, grande, con la sua voce della Smorfia. */
    private final class NumeroGrande extends JComponent {
        private int numero = -1;
        private boolean inRotazione;

        void mostra(int n) {
            numero = n;
            inRotazione = false;
            repaint();
        }

        void mostraRotazione(int n) {
            numero = n;
            inRotazione = true;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = qualita(g);
            int w = getWidth();
            int h = getHeight();
            g2.setColor(CASELLA);
            g2.fillRoundRect(0, 0, w, h, 32, 32);

            int altezzaTesto = (int) (h * 0.42);
            int diametro = Math.min(w - 40, h - altezzaTesto - 30);
            int cx = w / 2;
            int cy = 20 + diametro / 2;

            g2.setColor(inRotazione ? CASELLA_TESTO : (numero > 0 ? ULTIMO : SFONDO));
            g2.fillOval(cx - diametro / 2, cy - diametro / 2, diametro, diametro);
            g2.setStroke(new BasicStroke(Math.max(4, diametro / 30f)));
            g2.setColor(BIANCO);
            g2.drawOval(cx - diametro / 2, cy - diametro / 2, diametro, diametro);

            if (numero > 0) {
                g2.setFont(new Font(FONT, Font.BOLD, (int) (diametro * 0.55)));
                g2.setColor(BIANCO);
                disegnaCentrato(g2, String.valueOf(numero), cx, cy, (int) (diametro * 0.85));
            }

            int yTesto = cy + diametro / 2 + 15;
            int larghezza = w - 30;
            if (inRotazione) {
                g2.setFont(new Font(FONT, Font.BOLD, altezzaTesto / 4));
                g2.setColor(ESTRATTO);
                disegnaCentrato(g2, "Estrazione in corso...", cx, yTesto + altezzaTesto / 3, larghezza);
            } else if (numero > 0) {
                Smorfia.Voce voce = smorfia.voce(numero);
                int dimNap = altezzaTesto / 3;
                int fine = disegnaParagrafo(g2, voce.dialetto(), new Font(FONT, Font.BOLD, dimNap),
                        ESTRATTO, cx, yTesto, larghezza, altezzaTesto * 0.6);
                if (!voce.dialetto().equals(voce.italiano())) {
                    disegnaParagrafo(g2, "(" + voce.italiano() + ")", new Font(FONT, Font.ITALIC, dimNap * 3 / 4),
                            BIANCO, cx, fine + 6, larghezza, yTesto + altezzaTesto - fine);
                }
            } else {
                g2.setFont(new Font(FONT, Font.BOLD, altezzaTesto / 5));
                g2.setColor(BIANCO);
                disegnaCentrato(g2, "Premi ESTRAI per iniziare!", cx, yTesto + altezzaTesto / 3, larghezza);
            }
        }

        /** Disegna un testo su più righe, riducendo il font finché non sta nell'altezza; ritorna la y finale. */
        private int disegnaParagrafo(Graphics2D g2, String testo, Font font, Color colore,
                                     int cx, int y, int larghezza, double altezzaMax) {
            FontMetrics fm = g2.getFontMetrics(font);
            List<String> righe = aCapo(testo, fm, larghezza);
            while (righe.size() * fm.getHeight() > altezzaMax && font.getSize() > 10) {
                font = font.deriveFont(font.getSize() - 2f);
                fm = g2.getFontMetrics(font);
                righe = aCapo(testo, fm, larghezza);
            }
            g2.setFont(font);
            g2.setColor(colore);
            for (String riga : righe) {
                y += fm.getAscent();
                g2.drawString(riga, cx - fm.stringWidth(riga) / 2, y);
                y += fm.getDescent() + fm.getLeading();
            }
            return y;
        }
    }

    /** Barra in basso con gli ultimi N numeri estratti, dal più recente. */
    private final class Sequenza extends JComponent {
        private final int ultimiN;

        Sequenza(int ultimiN) {
            this.ultimiN = ultimiN;
            setPreferredSize(new Dimension(100, 110));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = qualita(g);
            int w = getWidth();
            int h = getHeight();
            g2.setColor(CASELLA);
            g2.fillRoundRect(0, 0, w, h, 24, 24);

            int margine = 14;
            g2.setFont(new Font(FONT, Font.BOLD, h / 5));
            g2.setColor(BIANCO);
            String etichetta = "Ultimi numeri:";
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(etichetta, margine, (h + fm.getAscent() - fm.getDescent()) / 2);
            int x = margine * 2 + fm.stringWidth(etichetta);

            List<Integer> estratti = estrazione.estratti();
            int diametro = h - 2 * margine;
            int passo = diametro + margine;
            int quanti = Math.min(ultimiN, Math.min(estratti.size(), (w - x) / passo));
            Font font = new Font(FONT, Font.BOLD, (int) (diametro * 0.5));
            for (int i = 0; i < quanti; i++) {
                int n = estratti.get(estratti.size() - 1 - i);
                g2.setColor(i == 0 ? ULTIMO : ESTRATTO);
                g2.fillOval(x, margine, diametro, diametro);
                g2.setColor(i == 0 ? BIANCO : ESTRATTO_TESTO);
                g2.setFont(font);
                disegnaCentrato(g2, String.valueOf(n), x + diametro / 2, margine + diametro / 2, diametro - 8);
                x += passo;
            }
        }
    }

    // ---------------------------------------------------------------- avvio

    public static void main(String[] args) {
        int ultimiN = 15;
        for (String a : args) {
            if (a.startsWith("--ultimi=")) {
                ultimiN = Integer.parseInt(a.substring("--ultimi=".length()));
            }
        }
        int n = ultimiN;
        UIManager.put("OptionPane.yesButtonText", "Sì");
        UIManager.put("OptionPane.noButtonText", "No");
        UIManager.put("OptionPane.cancelButtonText", "Annulla");
        UIManager.put("OptionPane.okButtonText", "OK");
        SwingUtilities.invokeLater(() -> new Tombolone(n).setVisible(true));
    }
}
