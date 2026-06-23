package ArbolDeJuego;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class TresEnRayaGUI extends JFrame implements ActionListener {
    private JButton[][] botones = new JButton[3][3];
    private JTextArea consola;
    private char[][] tablero = new char[3][3];
    private char jugadorHumano = 'O';
    private char jugadorIA = 'X';
    private boolean turnoHumano = true;

    public TresEnRayaGUI() {
        setTitle("Tres en Raya - IA Minimax");
        setSize(400, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // Panel del tablero
        JPanel panelTablero = new JPanel();
        panelTablero.setLayout(new GridLayout(3, 3));

        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                botones[i][j] = new JButton("");
                botones[i][j].setFont(new Font("Arial", Font.BOLD, 60));
                botones[i][j].setFocusPainted(false);
                botones[i][j].addActionListener(this);
                panelTablero.add(botones[i][j]);
                tablero[i][j] = '_';
            }
        }

        // Panel de consola simulada
        consola = new JTextArea(5, 20);
        consola.setEditable(false);
        consola.setBackground(Color.BLACK);
        consola.setForeground(Color.GREEN);
        consola.setFont(new Font("Monospaced", Font.PLAIN, 14));
        JScrollPane scroll = new JScrollPane(consola);

        add(panelTablero, BorderLayout.CENTER);
        add(scroll, BorderLayout.SOUTH);

        registrarLog("Juego iniciado. Tu turno ('O').");
        setVisible(true);
    }

    private void registrarLog(String mensaje) {
        consola.append("> " + mensaje + "\n");
        consola.setCaretPosition(consola.getDocument().getLength());
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (!turnoHumano) return;

        JButton botonPresionado = (JButton) e.getSource();

        // Buscar qué botón se presionó
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                if (botonPresionado == botones[i][j] && tablero[i][j] == '_') {
                    // Movimiento del jugador
                    tablero[i][j] = jugadorHumano;
                    botones[i][j].setText(String.valueOf(jugadorHumano));
                    botones[i][j].setForeground(Color.BLUE);
                    turnoHumano = false;

                    if (!verificarFinJuego()) {
                        registrarLog("Turno de la IA...");
                        SwingUtilities.invokeLater(this::hacerMovimientoIA);
                    }
                }
            }
        }
    }

    private void hacerMovimientoIA() {
        int mejorValor = Integer.MIN_VALUE;
        int mejorFila = -1, mejorCol = -1;

        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                if (tablero[i][j] == '_') {
                    tablero[i][j] = jugadorIA;
                    int valorMovimiento = minimax(tablero, 0, false);
                    tablero[i][j] = '_';

                    if (valorMovimiento > mejorValor) {
                        mejorFila = i;
                        mejorCol = j;
                        mejorValor = valorMovimiento;
                    }
                }
            }
        }

        tablero[mejorFila][mejorCol] = jugadorIA;
        botones[mejorFila][mejorCol].setText(String.valueOf(jugadorIA));
        botones[mejorFila][mejorCol].setForeground(Color.RED);
        registrarLog("IA jugó en fila " + mejorFila + ", col " + mejorCol);

        turnoHumano = true;
        verificarFinJuego();
    }

    // --- LÓGICA MINIMAX ---
    private int evaluar(char[][] b) {
        for (int fila = 0; fila < 3; fila++) {
            if (b[fila][0] == b[fila][1] && b[fila][1] == b[fila][2]) {
                if (b[fila][0] == jugadorIA) return +10;
                else if (b[fila][0] == jugadorHumano) return -10;
            }
        }
        for (int col = 0; col < 3; col++) {
            if (b[0][col] == b[1][col] && b[1][col] == b[2][col]) {
                if (b[0][col] == jugadorIA) return +10;
                else if (b[0][col] == jugadorHumano) return -10;
            }
        }
        if (b[0][0] == b[1][1] && b[1][1] == b[2][2]) {
            if (b[0][0] == jugadorIA) return +10;
            else if (b[0][0] == jugadorHumano) return -10;
        }
        if (b[0][2] == b[1][1] && b[1][1] == b[2][0]) {
            if (b[0][2] == jugadorIA) return +10;
            else if (b[0][2] == jugadorHumano) return -10;
        }
        return 0;
    }

    private boolean quedanMovimientos(char[][] b) {
        for (int i = 0; i < 3; i++) for (int j = 0; j < 3; j++) if (b[i][j] == '_') return true;
        return false;
    }

    private int minimax(char[][] b, int profundidad, boolean esMax) {
        int puntaje = evaluar(b);
        if (puntaje == 10 || puntaje == -10) return puntaje;
        if (!quedanMovimientos(b)) return 0;

        if (esMax) {
            int mejor = Integer.MIN_VALUE;
            for (int i = 0; i < 3; i++) {
                for (int j = 0; j < 3; j++) {
                    if (b[i][j] == '_') {
                        b[i][j] = jugadorIA;
                        mejor = Math.max(mejor, minimax(b, profundidad + 1, false));
                        b[i][j] = '_';
                    }
                }
            }
            return mejor;
        } else {
            int mejor = Integer.MAX_VALUE;
            for (int i = 0; i < 3; i++) {
                for (int j = 0; j < 3; j++) {
                    if (b[i][j] == '_') {
                        b[i][j] = jugadorHumano;
                        mejor = Math.min(mejor, minimax(b, profundidad + 1, true));
                        b[i][j] = '_';
                    }
                }
            }
            return mejor;
        }
    }

    private boolean verificarFinJuego() {
        int puntaje = evaluar(tablero);
        if (puntaje == 10) { registrarLog("¡La IA gana!"); turnoHumano = false; return true; }
        if (puntaje == -10) { registrarLog("¡Has ganado!"); turnoHumano = false; return true; }
        if (!quedanMovimientos(tablero)) { registrarLog("¡Es un empate!"); turnoHumano = false; return true; }
        return false;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(TresEnRayaGUI::new);
    }
}