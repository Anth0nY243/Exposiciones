package AStar;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.*;
import java.util.List;

public class GPSAStarGUI extends JFrame {

    // Clase interna para los nodos
    static class NodoGrafico {
        String nombre;
        int x, y;
        double g = Double.MAX_VALUE, h, f = Double.MAX_VALUE;
        NodoGrafico padre;
        Map<NodoGrafico, Double> vecinos = new HashMap<>();

        public NodoGrafico(String nombre, int x, int y, double h) {
            this.nombre = nombre;
            this.x = x;
            this.y = y;
            this.h = h;
        }

        // Ahora conectamos en ambas direcciones para que el tráfico afecte ida y vuelta
        public void conectarBidireccional(NodoGrafico destino, double costo) {
            this.vecinos.put(destino, costo);
            destino.vecinos.put(this, costo);
        }
    }

    private NodoGrafico parque, hospital, escuela, centro;
    private List<NodoGrafico> rutaCalculada = new ArrayList<>();
    private NodoGrafico[] todosLosNodos;
    private JPanel panelMapa;

    public GPSAStarGUI() {
        setTitle("GPS Visual - A* Interactivo (Clic para simular tráfico)");
        setSize(600, 450);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        inicializarMapa();

        panelMapa = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                g2.setColor(Color.WHITE);
                g2.fillRect(0, 0, getWidth(), getHeight());

                // 1. Dibujar todas las calles
                g2.setStroke(new BasicStroke(3));
                dibujarCalles(g2);

                // 2. Dibujar la ruta óptima
                if (!rutaCalculada.isEmpty()) {
                    g2.setStroke(new BasicStroke(6));
                    g2.setColor(new Color(50, 205, 50));
                    for (int i = 0; i < rutaCalculada.size() - 1; i++) {
                        NodoGrafico n1 = rutaCalculada.get(i);
                        NodoGrafico n2 = rutaCalculada.get(i + 1);
                        g2.drawLine(n1.x, n1.y, n2.x, n2.y);
                    }
                }

                // 3. Dibujar los nodos
                dibujarNodos(g2);
            }
        };

        panelMapa.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                manejarClicEnMapa(e.getX(), e.getY());
            }
        });

        JPanel panelBotones = new JPanel();
        JButton btnCalcular = new JButton("Calcular Ruta A*");
        JButton btnReiniciar = new JButton("Reiniciar Mapa");

        btnCalcular.addActionListener(e -> {
            calcularAStar(parque, centro);
            panelMapa.repaint();
        });

        btnReiniciar.addActionListener(e -> {
            rutaCalculada.clear();
            inicializarMapa(); // Restaura los costos originales
            panelMapa.repaint();
        });

        panelBotones.add(btnCalcular);
        panelBotones.add(btnReiniciar);

        add(panelMapa, BorderLayout.CENTER);
        add(panelBotones, BorderLayout.SOUTH);
        setLocationRelativeTo(null);
        setVisible(true);
    }

    private void inicializarMapa() {
        parque = new NodoGrafico("Parque", 100, 100, 10);
        hospital = new NodoGrafico("Hospital", 450, 100, 5);
        escuela = new NodoGrafico("Escuela", 100, 300, 3);
        centro = new NodoGrafico("Centro", 450, 300, 0);

        todosLosNodos = new NodoGrafico[]{parque, hospital, escuela, centro};

        parque.conectarBidireccional(hospital, 6);
        parque.conectarBidireccional(escuela, 4);
        hospital.conectarBidireccional(centro, 6);
        hospital.conectarBidireccional(escuela, 2);
        escuela.conectarBidireccional(centro, 3);
    }

    private void manejarClicEnMapa(int mouseX, int mouseY) {
        for (NodoGrafico n : todosLosNodos) {
            for (Map.Entry<NodoGrafico, Double> arista : n.vecinos.entrySet()) {
                NodoGrafico vecino = arista.getKey();

                double distancia = distanciaPuntoASegmento(mouseX, mouseY, n.x, n.y, vecino.x, vecino.y);

                if (distancia < 10.0) {
                    n.vecinos.put(vecino, 50.0);
                    vecino.vecinos.put(n, 50.0);

                    calcularAStar(parque, centro);
                    panelMapa.repaint();
                    return;
                }
            }
        }
    }

    // Fórmula matemática para saber a qué distancia está un punto de una línea segmentada
    private double distanciaPuntoASegmento(double px, double py, double x1, double y1, double x2, double y2) {
        double l2 = Math.pow(x1 - x2, 2) + Math.pow(y1 - y2, 2);
        if (l2 == 0) return Math.hypot(px - x1, py - y1);
        double t = Math.max(0, Math.min(1, ((px - x1) * (x2 - x1) + (py - y1) * (y2 - y1)) / l2));
        double proyeccionX = x1 + t * (x2 - x1);
        double proyeccionY = y1 + t * (y2 - y1);
        return Math.hypot(px - proyeccionX, py - proyeccionY);
    }

    private void dibujarCalles(Graphics2D g2) {
        Set<String> dibujadas = new HashSet<>();
        for (NodoGrafico n : todosLosNodos) {
            for (Map.Entry<NodoGrafico, Double> vecino : n.vecinos.entrySet()) {
                String idCalle1 = n.nombre + "-" + vecino.getKey().nombre;
                String idCalle2 = vecino.getKey().nombre + "-" + n.nombre;

                if (dibujadas.contains(idCalle1) || dibujadas.contains(idCalle2)) continue;
                dibujadas.add(idCalle1);

                double costo = vecino.getValue();

                // Si el costo es 50, pintamos la calle de rojo oscuro para mostrar el tráfico
                if (costo == 50.0) g2.setColor(new Color(178, 34, 34));
                else g2.setColor(Color.LIGHT_GRAY);

                g2.drawLine(n.x, n.y, vecino.getKey().x, vecino.getKey().y);

                int midX = (n.x + vecino.getKey().x) / 2;
                int midY = (n.y + vecino.getKey().y) / 2;
                g2.setColor(Color.BLACK);
                g2.setFont(new Font("Arial", Font.BOLD, 14));
                g2.drawString(costo + " min", midX, midY - 10);
            }
        }
    }

    private void dibujarNodos(Graphics2D g2) {
        for (NodoGrafico n : todosLosNodos) {
            g2.setColor(Color.DARK_GRAY);
            g2.fillOval(n.x - 20, n.y - 20, 40, 40);
            g2.setColor(Color.WHITE);
            g2.setFont(new Font("Arial", Font.BOLD, 12));
            g2.drawString(n.nombre.substring(0, 1), n.x - 5, n.y + 5); // Dibuja la inicial

            g2.setColor(Color.BLACK);
            g2.setFont(new Font("Arial", Font.BOLD, 14));
            g2.drawString(n.nombre + " (h=" + (int)n.h + ")", n.x - 30, n.y - 25);
        }
    }

    private void calcularAStar(NodoGrafico inicio, NodoGrafico objetivo) {
        for (NodoGrafico n : todosLosNodos) {
            n.g = Double.MAX_VALUE;
            n.f = Double.MAX_VALUE;
            n.padre = null;
        }

        PriorityQueue<NodoGrafico> abierta = new PriorityQueue<>(Comparator.comparingDouble(n -> n.f));
        Set<NodoGrafico> cerrada = new HashSet<>();

        inicio.g = 0;
        inicio.f = inicio.h;
        abierta.add(inicio);

        while (!abierta.isEmpty()) {
            NodoGrafico actual = abierta.poll();

            if (actual == objetivo) {
                reconstruirRuta(actual);
                return;
            }

            cerrada.add(actual);

            for (Map.Entry<NodoGrafico, Double> arista : actual.vecinos.entrySet()) {
                NodoGrafico vecino = arista.getKey();
                double costoTentativoG = actual.g + arista.getValue();

                if (cerrada.contains(vecino) && costoTentativoG >= vecino.g) continue;

                if (!abierta.contains(vecino) || costoTentativoG < vecino.g) {
                    vecino.padre = actual;
                    vecino.g = costoTentativoG;
                    vecino.f = vecino.g + vecino.h;
                    if (!abierta.contains(vecino)) abierta.add(vecino);
                }
            }
        }
    }

    private void reconstruirRuta(NodoGrafico destino) {
        rutaCalculada.clear();
        NodoGrafico actual = destino;
        while (actual != null) {
            rutaCalculada.add(actual);
            actual = actual.padre;
        }
        Collections.reverse(rutaCalculada);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(GPSAStarGUI::new);
    }
}