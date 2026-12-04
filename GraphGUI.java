// Einzelne Importe (kein java.awt.*), damit es keinen Konflikt
// zwischen java.awt.List und unserer eigenen Klasse List gibt.
import javax.swing.JFrame;
import javax.swing.JPanel;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.BasicStroke;
import java.awt.Dimension;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 * Die Klasse Adjazenzliste nimmt eine Adjazenzmatrix, baut daraus einen Graphen
 * und aus dem Graphen die Adjazenzliste, die man sich anzeigen lassen kann.
 */
public class GraphGUI
{
    // Standard-Matrix (die Strassenkarte), falls keine andere uebergeben wird
    public String[][] adjazenzmatrix = {{"","A","B","C","D","E","F","G","H","I","J","K","L","M","N","O","P","Q","R"},
            {"A","-","69","","36","","","","","","","","36","22","","","","",""},
            {"B","69","-","","64","","","","30","34","","64","","","","","","","32"},
            {"C","","","-","","","","","","40","","","31","","","","23","",""},
            {"D","36","64","","-","","","","","","","95","","20","","","","",""},
            {"E","","","","","-","79","60","","","31","","","","102","","","",""},
            {"F","","","","","79","-","","","","29","","","","14","57","","",""},
            {"G","","","","","60","","-","","","58","58","","","","","","30",""},
            {"H","","30","","","","","","-","65","31","106","","","","34","","29",""},
            {"I","","34","40","","","","","65","-","","","43","","","55","","",""},
            {"J","","","","","31","29","58","31","","-","","","","","25","","20",""},
            {"K","","64","","95","","","58","106","","","-","","","","","","","40"},
            {"L","36","","31","","","","","","43","","","-","","","","12","",""},
            {"M","22","","","20","","","","","","","","","-","","","29","","30"},
            {"N","","","","","102","14","","","","","","","","-","91","","",""},
            {"O","","","","","","57","","34","55","25","","","","91","-","","",""},
            {"P","","","23","","","","","","","","","12","29","","","-","",""},
            {"Q","","","","","","","30","29","","20","","","","","","","-","23"},
            {"R","","32","","","","","","","","","40","","30","","","","23","-"}};

    private Graph graph;

    // Die Adjazenzliste als Liste aus Listen von Kanten:
    // Pro Knoten eine innere Liste mit allen Kanten an diesem Knoten.
    // Die Reihenfolge ist dieselbe wie bei graph.getVertices(),
    // die 1. innere Liste gehoert also zu A, die 2. zu B usw.
    private List<List<Edge>> liste;
    private JFrame fenster = new JFrame("Graph");
    /**
     * Benutzt die eingebaute Strassenkarte als Matrix.
     */
    public GraphGUI()
    {
        erstelleGraphen(adjazenzmatrix);
        erstelleAdjazenzliste(graph);
    }

    public GraphGUI(String[][] pMatrix)
    {
        adjazenzmatrix = pMatrix;
        erstelleGraphen(adjazenzmatrix);
        erstelleAdjazenzliste(graph);
    }

    public GraphGUI(Graph pGraph){
        graph = pGraph;
        zeigeGraphVisuell();
    }

    public void ladeGraph(Graph pGraph){
        graph = pGraph;
        fenster.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        fenster.add(new GraphPanel());
        fenster.pack();
        fenster.setLocationRelativeTo(null);
        fenster.setVisible(true);
    }
    private void erstelleGraphen(String[][] pMatrix){
        graph = new Graph();

        // 1. Alle Knoten aus der Kopfzeile anlegen (Index 0 ist leer)
        for (int i = 1; i < pMatrix[0].length; i++) {
            graph.addVertex(new Vertex(pMatrix[0][i]));
        }

        // 2. Kanten anlegen (obere Haelfte reicht, Matrix ist symmetrisch)
        for (int i = 1; i < pMatrix.length; i++) {
            for (int j = i + 1; j < pMatrix[i].length; j++) {
                String eintrag = pMatrix[i][j];
                if (!eintrag.equals("") && !eintrag.equals("-")) {
                    Vertex start = graph.getVertex(pMatrix[i][0]);
                    Vertex ziel  = graph.getVertex(pMatrix[0][j]);
                    double gewicht = Double.parseDouble(eintrag);
                    graph.addEdge(new Edge(start, ziel, gewicht));
                }
            }
        }
    }

    private List<List<Edge>> erstelleAdjazenzliste(Graph graph){
        liste = new List<List<Edge>>();

        // Alle Knoten durchlaufen (getVertices steht schon am Anfang)
        List<Vertex> knoten = graph.getVertices();
        while (knoten.hasAccess()) {
            Vertex aktuell = knoten.getContent();

            // Alle Kanten dieses Knotens als innere Liste
            // (getEdges liefert schon eine neue Liste)
            List<Edge> kanten = graph.getEdges(aktuell);

            // Innere Liste in die aeussere Liste einfuegen
            liste.append(kanten);
            knoten.next();
        }
        return liste;
    }

    // ---------- Anzeigen ----------

    

    /**
     * Zeigt alle Knoten und Kanten des Graphen im Terminal an.
     */
    public void zeigeGraph(){
        System.out.print("Knoten: ");
        List<Vertex> knoten = graph.getVertices();
        while (knoten.hasAccess()) {
            System.out.print(knoten.getContent().getID());
            knoten.next();
            if (knoten.hasAccess()) {
                System.out.print(", ");
            }
        }
        System.out.println();

        System.out.println("Kanten:");
        List<Edge> kanten = graph.getEdges();
        while (kanten.hasAccess()) {
            Edge kante = kanten.getContent();
            Vertex[] paar = kante.getVertices();
            System.out.println("  " + paar[0].getID() + " - " + paar[1].getID()
                + " : " + (int) kante.getWeight());
            kanten.next();
        }
    }

    /**
     * Zeigt die Matrix als Tabelle im Terminal an.
     */
    public void zeigeMatrix(){
        for(int y = 0; y < adjazenzmatrix.length;y++){
            for(int x = 0; x < adjazenzmatrix.length;x++){
                ausgabe_Zeichen(adjazenzmatrix[x][y]);
                System.out.print("|");
            }
            System.out.println();
        }
    }

    private void ausgabe_Zeichen(String pWert){
        switch(pWert.length()){
            case 0:
                System.out.print("   ");
                break;
            case 1:
                System.out.print("  "+pWert);
                break;
            case 2:
                System.out.print(" "+pWert);
                break;
            case 3:
                System.out.print(""+pWert);
                break;
            default: 
                System.out.print("xxx");
        }
    }

    // ---------- Graph zeichnen ----------

    /**
     * Oeffnet ein Fenster und zeichnet den Graphen:
     * Knoten als Kreise, Kanten als Linien mit ihrem Gewicht.
     * Die Knoten kann man mit der Maus verschieben.
     */
    public void zeigeGraphVisuell(){
        //JFrame fenster = new JFrame("Graph");
        fenster.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        fenster.add(new GraphPanel());
        fenster.pack();
        fenster.setLocationRelativeTo(null);
        fenster.setVisible(true);
    }

    /**
     * Innere Klasse: Die Zeichenflaeche fuer den Graphen.
     */
    private class GraphPanel extends JPanel
    {
        private static final int RADIUS = 18;   // Radius der Knotenkreise
        private static final int RAND = 40;     // Abstand zum Fensterrand

        private Vertex[] knoten;    // alle Knoten
        private double[] x, y;      // Position jedes Knotens im Fenster
        private int[] von, nach;    // Kante k geht von knoten[von[k]] nach knoten[nach[k]]
        private double[] gewicht;   // Gewicht der Kante k
        private int gezogen = -1;   // Index des Knotens, der gerade mit der Maus gezogen wird

        GraphPanel(){
            setPreferredSize(new Dimension(900, 700));
            setBackground(Color.WHITE);
            liesGraph();
            berechnePositionen();
            passeAnFenster(900, 700);
            entferneUeberlappungen(900, 700);

            // Knoten mit der Maus verschieben
            MouseAdapter maus = new MouseAdapter() {
                    public void mousePressed(MouseEvent e){
                        gezogen = findeKnoten(e.getX(), e.getY());
                    }

                    public void mouseDragged(MouseEvent e){
                        if (gezogen >= 0) {
                            x[gezogen] = e.getX();
                            y[gezogen] = e.getY();
                            repaint();
                        }
                    }

                    public void mouseReleased(MouseEvent e){
                        gezogen = -1;
                    }
                };
            addMouseListener(maus);
            addMouseMotionListener(maus);
        }

        /**
         * Knoten und Kanten aus dem Graphen in Arrays uebertragen,
         * damit man sie einfach ueber einen Index ansprechen kann.
         */
        private void liesGraph(){
            // Knoten zaehlen und in ein Array kopieren
            List<Vertex> kListe = graph.getVertices();
            int n = 0;
            kListe.toFirst();
            while (kListe.hasAccess()) { n++; kListe.next(); }

            knoten = new Vertex[n];
            x = new double[n];
            y = new double[n];
            int i = 0;
            kListe.toFirst();
            while (kListe.hasAccess()) {
                knoten[i] = kListe.getContent();
                i++;
                kListe.next();
            }

            // Kanten zaehlen und in Arrays kopieren
            List<Edge> eListe = graph.getEdges();
            int m = 0;
            eListe.toFirst();
            while (eListe.hasAccess()) { m++; eListe.next(); }

            von = new int[m];
            nach = new int[m];
            gewicht = new double[m];
            int k = 0;
            eListe.toFirst();
            while (eListe.hasAccess()) {
                Edge kante = eListe.getContent();
                Vertex[] paar = kante.getVertices();
                von[k] = indexVon(paar[0]);
                nach[k] = indexVon(paar[1]);
                gewicht[k] = kante.getWeight();
                k++;
                eListe.next();
            }
        }

        private int indexVon(Vertex v){
            for (int i = 0; i < knoten.length; i++) {
                if (knoten[i] == v) return i;
            }
            return -1;
        }

        /**
         * Positionen der Knoten berechnen.
         * Idee: Zwei Knoten sollen auf dem Bild ungefaehr so weit auseinander
         * liegen, wie der kuerzeste Weg zwischen ihnen lang ist.
         * So sieht das Bild am Ende fast wie eine echte Strassenkarte aus.
         */
        private void berechnePositionen(){
            int n = knoten.length;
            if (n == 0) return;

            // 1. Kuerzeste Wege zwischen allen Knoten (Floyd-Warshall)
            double[][] d = new double[n][n];
            for (int i = 0; i < n; i++) {
                for (int j = 0; j < n; j++) {
                    d[i][j] = (i == j) ? 0 : Double.POSITIVE_INFINITY;
                }
            }
            for (int k = 0; k < von.length; k++) {
                d[von[k]][nach[k]] = Math.min(d[von[k]][nach[k]], gewicht[k]);
                d[nach[k]][von[k]] = d[von[k]][nach[k]];
            }
            for (int k = 0; k < n; k++)
                for (int i = 0; i < n; i++)
                    for (int j = 0; j < n; j++)
                        if (d[i][k] + d[k][j] < d[i][j]) d[i][j] = d[i][k] + d[k][j];

            // Nicht verbundene Knoten bekommen einen grossen Abstand
            double max = 1;
            for (int i = 0; i < n; i++)
                for (int j = 0; j < n; j++)
                    if (d[i][j] != Double.POSITIVE_INFINITY && d[i][j] > max) max = d[i][j];
            for (int i = 0; i < n; i++)
                for (int j = 0; j < n; j++)
                    if (d[i][j] == Double.POSITIVE_INFINITY) d[i][j] = max * 1.2;

            // 2. Start: alle Knoten auf einem Kreis
            for (int i = 0; i < n; i++) {
                x[i] = max * Math.cos(2 * Math.PI * i / n);
                y[i] = max * Math.sin(2 * Math.PI * i / n);
            }

            // 3. Knoten schrittweise so verschieben, dass die Abstaende
            //    immer besser zu den kuerzesten Wegen passen
            for (int runde = 0; runde < 300; runde++) {
                for (int i = 0; i < n; i++) {
                    double sx = 0, sy = 0, sw = 0;
                    for (int j = 0; j < n; j++) {
                        if (i == j) continue;
                        double dx = x[i] - x[j];
                        double dy = y[i] - y[j];
                        double abstand = Math.sqrt(dx * dx + dy * dy);
                        if (abstand < 0.0001) abstand = 0.0001;
                        double w = 1.0 / (d[i][j] * d[i][j]);  // nahe Knoten zaehlen mehr
                        sx += w * (x[j] + d[i][j] * dx / abstand);
                        sy += w * (y[j] + d[i][j] * dy / abstand);
                        sw += w;
                    }
                    if (sw > 0) {
                        x[i] = sx / sw;
                        y[i] = sy / sw;
                    }
                }
            }
        }

        /**
         * Die berechneten Positionen so verschieben und skalieren,
         * dass der Graph genau ins Fenster passt.
         */
        private void passeAnFenster(int breite, int hoehe){
            int n = knoten.length;
            if (n == 0) return;
            double minX = x[0], maxX = x[0], minY = y[0], maxY = y[0];
            for (int i = 1; i < n; i++) {
                minX = Math.min(minX, x[i]); maxX = Math.max(maxX, x[i]);
                minY = Math.min(minY, y[i]); maxY = Math.max(maxY, y[i]);
            }
            double bx = Math.max(maxX - minX, 1);
            double by = Math.max(maxY - minY, 1);
            double faktor = Math.min((breite - 2 * RAND) / bx, (hoehe - 2 * RAND) / by);
            double versatzX = (breite - bx * faktor) / 2;
            double versatzY = (hoehe - by * faktor) / 2;
            for (int i = 0; i < n; i++) {
                x[i] = versatzX + (x[i] - minX) * faktor;
                y[i] = versatzY + (y[i] - minY) * faktor;
            }
        }

        /**
         * Feinschliff: Liegt ein Knoten zu nah an einer fremden Kante
         * (die Linie liefe sonst durch ihn hindurch) oder zu nah an einem
         * anderen Knoten, wird er ein Stueck weggeschoben.
         */
        private void entferneUeberlappungen(int breite, int hoehe){
            int n = knoten.length;
            double minKante = 2.2 * RADIUS;   // Mindestabstand Knoten - fremde Kante
            double minKnoten = 3.5 * RADIUS;  // Mindestabstand Knoten - Knoten
            for (int runde = 0; runde < 300; runde++) {
                // Knoten von fremden Kanten wegschieben
                for (int i = 0; i < n; i++) {
                    for (int k = 0; k < von.length; k++) {
                        int a = von[k], b = nach[k];
                        if (a == i || b == i) continue;
                        // naechster Punkt auf der Strecke a-b
                        double ex = x[b] - x[a], ey = y[b] - y[a];
                        double laenge2 = ex * ex + ey * ey;
                        if (laenge2 < 1) continue;
                        double t = ((x[i] - x[a]) * ex + (y[i] - y[a]) * ey) / laenge2;
                        t = Math.max(0, Math.min(1, t));
                        double px = x[a] + t * ex, py = y[a] + t * ey;
                        double dx = x[i] - px, dy = y[i] - py;
                        double abstand = Math.sqrt(dx * dx + dy * dy);
                        if (abstand < minKante) {
                            if (abstand < 0.01) { dx = -ey; dy = ex; abstand = Math.sqrt(laenge2); }
                            double schub = (minKante - abstand) * 0.3;
                            x[i] += dx / abstand * schub;
                            y[i] += dy / abstand * schub;
                            x[a] -= dx / abstand * schub / 2;
                            y[a] -= dy / abstand * schub / 2;
                            x[b] -= dx / abstand * schub / 2;
                            y[b] -= dy / abstand * schub / 2;
                        }
                    }
                }
                // Knoten voneinander wegschieben
                for (int i = 0; i < n; i++) {
                    for (int j = i + 1; j < n; j++) {
                        double dx = x[i] - x[j], dy = y[i] - y[j];
                        double abstand = Math.sqrt(dx * dx + dy * dy);
                        if (abstand < minKnoten) {
                            if (abstand < 0.01) { dx = 1; dy = 0; abstand = 1; }
                            double schub = (minKnoten - abstand) * 0.25;
                            x[i] += dx / abstand * schub; y[i] += dy / abstand * schub;
                            x[j] -= dx / abstand * schub; y[j] -= dy / abstand * schub;
                        }
                    }
                }
            }
            passeAnFenster(breite, hoehe);  // danach wieder ins Fenster einpassen
        }

        /**
         * Gibt den Index des Knotens an der Mausposition zurueck (oder -1).
         */
        private int findeKnoten(int mx, int my){
            for (int i = knoten.length - 1; i >= 0; i--) {
                double dx = mx - x[i], dy = my - y[i];
                if (dx * dx + dy * dy <= RADIUS * RADIUS) return i;
            }
            return -1;
        }

        protected void paintComponent(Graphics g0){
            super.paintComponent(g0);
            Graphics2D g = (Graphics2D) g0;
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            // 1. Kanten als Linien
            g.setStroke(new BasicStroke(2));
            g.setColor(new Color(150, 150, 150));
            for (int k = 0; k < von.length; k++) {
                g.drawLine((int) x[von[k]], (int) y[von[k]], (int) x[nach[k]], (int) y[nach[k]]);
            }

            // 2. Gewichte in die Mitte der Kanten
            g.setFont(new Font("Arial", Font.PLAIN, 12));
            FontMetrics fm = g.getFontMetrics();
            for (int k = 0; k < von.length; k++) {
                String text = "" + (int) gewicht[k];
                int mx = (int) ((x[von[k]] + x[nach[k]]) / 2);
                int my = (int) ((y[von[k]] + y[nach[k]]) / 2);
                int w = fm.stringWidth(text);
                int h = fm.getAscent();
                g.setColor(Color.WHITE);
                g.fillRect(mx - w / 2 - 2, my - h / 2 - 1, w + 4, h + 2);
                g.setColor(new Color(180, 60, 40));
                g.drawString(text, mx - w / 2, my + h / 2 - 1);
            }

            // 3. Knoten als Kreise mit Beschriftung
            g.setFont(new Font("Arial", Font.BOLD, 15));
            fm = g.getFontMetrics();
            for (int i = 0; i < knoten.length; i++) {
                int kx = (int) x[i] - RADIUS;
                int ky = (int) y[i] - RADIUS;
                g.setColor(i == gezogen ? new Color(255, 200, 90) : new Color(170, 210, 240));
                g.fillOval(kx, ky, 2 * RADIUS, 2 * RADIUS);
                g.setColor(Color.BLACK);
                g.drawOval(kx, ky, 2 * RADIUS, 2 * RADIUS);
                String id = knoten[i].getID();
                g.drawString(id, (int) x[i] - fm.stringWidth(id) / 2, (int) y[i] + fm.getAscent() / 2 - 2);
            }
        }
    }

    // ---------- Holen ----------

    /**
     * Gibt den Graphen zurueck (in BlueJ mit "Holen" auf die Objektleiste legen).
     */
    public Graph getGraph(){
        return graph;
    }

    /**
     * Gibt die Adjazenzliste als Liste aus Listen zurueck
     * (in BlueJ mit "Holen" auf die Objektleiste legen).
     */
    public List<List<Edge>> getAdjazenzliste(){
        return liste;
    }
}