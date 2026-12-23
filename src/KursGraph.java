import java.awt.BasicStroke;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.JPanel;

/** Zeichnet Kurse als Linie. Erwartet den ältesten Kurs zuerst. */
public class KursGraph extends JPanel {

    private double[] kurse = new double[0];

    public KursGraph() {
        setBackground(Farben.FLAECHE);
    }

    public void setKurse(double[] kurse) {
        this.kurse = kurse;
        repaint(); // sagt Java: bitte neu zeichnen
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (kurse.length < 2) {
            g.setColor(Farben.TEXT_LEISE);
            g.drawString("Noch keine Kurse geladen", 20, 30);
            return;
        }

        double min = kurse[0];
        double max = kurse[0];
        for (double kurs : kurse) {
            min = Math.min(min, kurs);
            max = Math.max(max, kurs);
        }
        double spanne = max - min;
        if (spanne == 0) {
            spanne = 1; // sonst würde durch 0 geteilt
        }

        int links = 65;
        int rand = 20;
        int breite = getWidth() - links - rand;
        int hoehe = getHeight() - 2 * rand;

        Graphics2D stift = (Graphics2D) g;
        stift.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // drei Hilfslinien mit Beschriftung: Höchstkurs, Mitte, Tiefstkurs
        for (int i = 0; i <= 2; i++) {
            int y = rand + hoehe * i / 2;
            stift.setColor(Farben.LINIE);
            stift.drawLine(links, y, links + breite, y);
            stift.setColor(Farben.TEXT_LEISE);
            stift.drawString(String.format("%.2f", max - (max - min) * i / 2), 8, y + 5);
        }

        // jeden Kurs mit dem nächsten verbinden
        stift.setColor(Farben.AKZENT);
        stift.setStroke(new BasicStroke(2));
        for (int i = 0; i < kurse.length - 1; i++) {
            int x1 = links + breite * i / (kurse.length - 1);
            int x2 = links + breite * (i + 1) / (kurse.length - 1);
            int y1 = rand + (int) ((max - kurse[i]) / spanne * hoehe);
            int y2 = rand + (int) ((max - kurse[i + 1]) / spanne * hoehe);
            stift.drawLine(x1, y1, x2, y2);
        }
    }
}
