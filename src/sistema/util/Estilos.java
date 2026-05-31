package sistema.util;

import java.awt.*;

/**
 * Constantes de estilo — colores institucionales UTA (rojo y blanco).
 */
public final class Estilos {

    // ── Paleta UTA ─────────────────────────────────────────────
    public static final Color ROJO_UTA       = new Color(180, 0,   0);
    public static final Color ROJO_OSCURO    = new Color(120, 0,   0);
    public static final Color ROJO_CLARO     = new Color(220, 50, 50);
    public static final Color BLANCO         = Color.WHITE;
    public static final Color GRIS_FONDO     = new Color(245, 245, 245);
    public static final Color GRIS_BORDE     = new Color(200, 200, 200);
    public static final Color NEGRO_TEXTO    = new Color(30,  30,  30);
    public static final Color ROJO_ERROR     = new Color(200, 0,   0);
    public static final Color VERDE_OK       = new Color(0,  140,  0);

    // ── Fuentes ────────────────────────────────────────────────
    public static final Font FUENTE_TITULO   = new Font("Segoe UI", Font.BOLD,  18);
    public static final Font FUENTE_SUBTIT   = new Font("Segoe UI", Font.BOLD,  13);
    public static final Font FUENTE_NORMAL   = new Font("Segoe UI", Font.PLAIN, 12);
    public static final Font FUENTE_PEQUENA  = new Font("Segoe UI", Font.PLAIN, 11);
    public static final Font FUENTE_BOTON    = new Font("Segoe UI", Font.BOLD,  12);

    private Estilos() {}

    /** Aplica estilo de botón principal (rojo/blanco). */
    public static void estilizarBotonPrimario(javax.swing.JButton btn) {
        btn.setBackground(ROJO_UTA);
        btn.setForeground(BLANCO);
        btn.setFont(FUENTE_BOTON);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }

    /** Aplica estilo de botón secundario (blanco/rojo). */
    public static void estilizarBotonSecundario(javax.swing.JButton btn) {
        btn.setBackground(BLANCO);
        btn.setForeground(ROJO_UTA);
        btn.setFont(FUENTE_BOTON);
        btn.setFocusPainted(false);
        btn.setBorder(javax.swing.BorderFactory.createLineBorder(ROJO_UTA, 1));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }

    /** Aplica estilo a un campo de texto. */
    public static void estilizarCampo(javax.swing.JTextField tf) {
        tf.setFont(FUENTE_NORMAL);
        tf.setBorder(javax.swing.BorderFactory.createCompoundBorder(
                javax.swing.BorderFactory.createLineBorder(GRIS_BORDE),
                javax.swing.BorderFactory.createEmptyBorder(4, 6, 4, 6)));
    }
}
