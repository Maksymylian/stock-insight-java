import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import javax.swing.UIManager;
import javax.swing.plaf.basic.BasicScrollBarUI;

/** Der Inhalt des Fensters: oben Auswahl und Eingabe, unten Bericht und Graph. */
public class AktienFenster extends JPanel {

    private JTextField eingabe = new JTextField(20);
    private JButton knopf = new JButton("Anzeigen");
    private JLabel kursAnzeige = new JLabel("Noch keine Aktie ausgewählt");
    private JTextArea bericht = new JTextArea("Hier erscheint der Bericht von Claude.");
    private KursGraph graph = new KursGraph();

    public AktienFenster() {
        setLayout(new BorderLayout(16, 16));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        setBackground(Farben.HINTERGRUND);
        add(baueOben(), BorderLayout.NORTH);
        add(baueLinks(), BorderLayout.WEST);
        add(baueMitte(), BorderLayout.CENTER);

        knopf.addActionListener(e -> zeigeAktie());
        eingabe.addActionListener(e -> zeigeAktie()); // Enter-Taste
    }

    private JPanel baueOben() {
        JLabel titel = baueText("Aktieninformation", 24, Font.BOLD, Farben.TEXT);
        gestalteEingabe();

        JPanel eingabeZeile = new JPanel(new BorderLayout(8, 0));
        eingabeZeile.setOpaque(false); // durchsichtig, Hintergrund scheint durch
        eingabeZeile.add(baueText("Aktie:", 14, Font.PLAIN, Farben.TEXT), BorderLayout.WEST);
        eingabeZeile.add(eingabe, BorderLayout.CENTER);
        eingabeZeile.add(knopf, BorderLayout.EAST);

        JPanel oben = new JPanel(new GridLayout(3, 1, 0, 6));
        oben.setOpaque(false);
        oben.add(titel);
        // Falls ein  neuer Eintrag in der Hashmap entsteht muss ich den Firmennamen hinzufügen

        oben.add(baueText("Zur Auswahl: SAP, Siemens, BMW, Apple, Microsoft, Nvidia, Anthropic, Coca-Cola",
                13, Font.PLAIN, Farben.TEXT_LEISE));
        oben.add(eingabeZeile);
        return oben;
    }

    private JLabel baueText(String text, int groesse, int stil, Color farbe) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("SansSerif", stil, groesse));
        label.setForeground(farbe);
        return label;
    }

    private void gestalteEingabe() {
        eingabe.setFont(new Font("SansSerif", Font.PLAIN, 14));
        eingabe.setBackground(Farben.FLAECHE);
        eingabe.setForeground(Farben.TEXT);
        eingabe.setCaretColor(Farben.TEXT); // der blinkende Strich
        eingabe.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Farben.LINIE),
                BorderFactory.createEmptyBorder(6, 10, 6, 10)));

        knopf.setFont(new Font("SansSerif", Font.BOLD, 14));
        knopf.setBackground(Farben.AKZENT);
        knopf.setForeground(Farben.HINTERGRUND);
        knopf.setOpaque(true);
        knopf.setFocusPainted(false);
        knopf.setBorder(BorderFactory.createEmptyBorder(6, 20, 6, 20));
    }

    private JPanel baueLinks() {
        bericht.setEditable(false);
        bericht.setLineWrap(true);
        bericht.setWrapStyleWord(true);
        bericht.setFont(new Font("SansSerif", Font.PLAIN, 14));
        bericht.setBackground(Farben.FLAECHE);
        bericht.setForeground(Farben.TEXT);
        bericht.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JScrollPane scroll = new JScrollPane(bericht);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getVerticalScrollBar().setUI(new BasicScrollBarUI() {
            @Override
            protected void configureScrollBarColors() {
                thumbColor = Farben.LINIE;
                trackColor = Farben.FLAECHE;
            }

            // die hellen Pfeil-Knöpfe ausblenden
            @Override
            protected JButton createIncreaseButton(int richtung) {
                return baueLeerenKnopf();
            }

            @Override
            protected JButton createDecreaseButton(int richtung) {
                return baueLeerenKnopf();
            }
        });

        JPanel links = new JPanel(new BorderLayout(0, 8));
        links.setOpaque(false);
        links.setPreferredSize(new Dimension(290, 0));
        links.add(baueText("Claude-Bericht", 18, Font.BOLD, Farben.TEXT), BorderLayout.NORTH);
        links.add(scroll, BorderLayout.CENTER);
        links.add(baueText(" Created by Maximilian Gasch" , 12, Font.PLAIN, Farben.TEXT_LEISE),
                BorderLayout.SOUTH);
        return links;
    }

    private JButton baueLeerenKnopf() {
        JButton leer = new JButton();
        leer.setPreferredSize(new Dimension(0, 0));
        return leer;
    }

    private JPanel baueMitte() {
        kursAnzeige.setFont(new Font("SansSerif", Font.BOLD, 18));
        kursAnzeige.setForeground(Farben.TEXT);
        JPanel mitte = new JPanel(new BorderLayout(0, 8));
        mitte.setOpaque(false);
        mitte.add(kursAnzeige, BorderLayout.NORTH);
        mitte.add(graph, BorderLayout.CENTER);
        return mitte;
    }

    /** Wird beim Klick auf den Knopf oder bei Enter aufgerufen. */
    private void zeigeAktie() {
        String name = eingabe.getText().trim();
        if (name.isEmpty()) {
            kursAnzeige.setText("Bitte eine Aktie eingeben");
            return;
        }
        String symbol = new Main().auswahlAktienRichtig(name);
        if (symbol == null) {
            kursAnzeige.setText(name + " wurde nicht gefunden");
            return;
        }

        try {
            String url = BoersenApi.baueUrlString(symbol, "TIME_SERIES_DAILY");
            String csv = BoersenApi.ladeText(url);
            double[] kurse = BoersenApi.leseKurse(csv);

            double aktuell = kurse[kurse.length - 1];
            String waehrung = symbol.endsWith(".DEX") ? "€" : "$";
            kursAnzeige.setText(String.format("%s: %.2f %s", name, aktuell, waehrung));
            graph.setKurse(kurse);
            ladeBericht(name, kurse);
        } catch (Exception e) {
            // Meldung nicht ausgeben: Alpha Vantage kann darin deinen Key nennen
            kursAnzeige.setText("Laden fehlgeschlagen (Tageslimit, Key oder Internet?)");
        }
    }

    /** Holt den Bericht im Hintergrund, damit das Fenster nicht einfriert. */
    private void ladeBericht(String name, double[] kurse) {
        bericht.setText("Claude schreibt ...");
        knopf.setEnabled(false);
        eingabe.setEnabled(false);

        SwingWorker<String, Void> helfer = new SwingWorker<>() {
            @Override
            protected String doInBackground() throws Exception {
                String frage = ClaudeAPI.baueFrage(name, kurse);
                String json = ClaudeAPI.baueJson(frage);
                String antwort = ClaudeAPI.frageClaude(json);
                return ClaudeAPI.leseAntwort(antwort);
            }

            @Override
            protected void done() { // läuft, sobald Claude fertig ist
                try {
                    bericht.setText(get());
                    bericht.setCaretPosition(0); // nach oben scrollen
                } catch (Exception e) {
                    bericht.setText("Der Bericht konnte nicht geladen werden.");
                    System.out.println(e.getMessage());
                }
                knopf.setEnabled(true);
                eingabe.setEnabled(true);
            }
        };
        helfer.execute(); // startet die Arbeit
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                // gleiches Aussehen auf Mac und Windows, sonst ignoriert der Mac manche Farben
                UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
            } catch (Exception e) {
                System.out.println("Standard-Aussehen wird verwendet.");
            }
            UIManager.put("Button.select", Farben.LINIE); // Farbe beim Drücken
            JFrame fenster = new JFrame("Aktieninformation");
            fenster.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            fenster.add(new AktienFenster());
            fenster.setSize(950, 600);
            fenster.setLocationRelativeTo(null); // mittig
            fenster.setVisible(true);
        });
    }
}
