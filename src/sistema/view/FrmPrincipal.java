package sistema.view;

import sistema.util.Estilos;
import sistema.util.Sesion;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Ventana principal con menú lateral adaptado al perfil del usuario.
 * ADMIN   : acceso a todo.
 * EMPLEADO: solo Registrar Asistencia y Reportes.
 */
public class FrmPrincipal extends JFrame {

    private JPanel pnlContenido;
    private JLabel lblReloj;

    public FrmPrincipal() {
        initComponents();
        iniciarReloj();
    }

    private void initComponents() {
        boolean esAdmin = Sesion.getInstance().isAdmin();
        String  usuario = Sesion.getInstance().getUsuarioActual().getUsername();

        setTitle("Sistema de Empleados — UTA  |  " + usuario + " [" +
                 (esAdmin ? "ADMINISTRADOR" : "EMPLEADO") + "]");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1100, 680);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // ── Cabecera ──────────────────────────────────────────
        JPanel pnlTop = new JPanel(new BorderLayout());
        pnlTop.setBackground(Estilos.ROJO_UTA);
        pnlTop.setPreferredSize(new Dimension(0, 58));
        pnlTop.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));

        JLabel lblTitulo = new JLabel("🎓  Universidad Técnica de Ambato — Sistema de Empleados");
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblTitulo.setForeground(Estilos.BLANCO);

        lblReloj = new JLabel("", SwingConstants.RIGHT);
        lblReloj.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblReloj.setForeground(new Color(255, 220, 220));

        pnlTop.add(lblTitulo, BorderLayout.WEST);
        pnlTop.add(lblReloj,  BorderLayout.EAST);

        // ── Menú lateral ──────────────────────────────────────
        JPanel pnlMenu = new JPanel();
        pnlMenu.setLayout(new BoxLayout(pnlMenu, BoxLayout.Y_AXIS));
        pnlMenu.setBackground(Estilos.ROJO_OSCURO);
        pnlMenu.setPreferredSize(new Dimension(210, 0));
        pnlMenu.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));

        JLabel lblSec1 = seccion("ASISTENCIA");
        pnlMenu.add(lblSec1);
        pnlMenu.add(botonMenu("📋  Registrar Asistencia", () -> abrir(new FrmRegistroAsistencia())));
        pnlMenu.add(Box.createVerticalStrut(4));

        JLabel lblSec2 = seccion("CONSULTAS");
        pnlMenu.add(lblSec2);
        if (esAdmin) {
            pnlMenu.add(botonMenu("📊  Reporte por Empleado",  () -> abrir(new FrmReporteEmpleado())));
            pnlMenu.add(botonMenu("📅  Reporte por Fecha",     () -> abrir(new FrmReporteFecha())));
        } else {
            pnlMenu.add(botonMenu("📊  Mis Asistencias",       () -> abrir(new FrmConsultaEmpleado())));
        }
        pnlMenu.add(Box.createVerticalStrut(4));

        if (esAdmin) {
            JLabel lblSec3 = seccion("GESTIÓN EMPLEADOS");
            pnlMenu.add(lblSec3);
            pnlMenu.add(botonMenu("👥  Lista de Empleados",   () -> abrir(new FrmEmpleados())));
            pnlMenu.add(botonMenu("➕  Nuevo Empleado",       () -> abrir(new FrmEmpleadoForm(null))));
            pnlMenu.add(botonMenu("📷  Registrar Rostro",     () -> abrir(new FrmRegistroRostro())));
            pnlMenu.add(Box.createVerticalStrut(4));
        }

        pnlMenu.add(Box.createVerticalGlue());
        pnlMenu.add(botonMenu("🚪  Cerrar Sesión", this::cerrarSesion));

        // ── Panel contenido ───────────────────────────────────
        pnlContenido = new JPanel(new BorderLayout());
        pnlContenido.setBackground(Estilos.GRIS_FONDO);

        JLabel lblBienvenida = new JLabel(
                "<html><center><br><br>" +
                "<span style='font-size:22pt;color:#B40000;'><b>Bienvenido, " + usuario + "</b></span><br><br>" +
                "<span style='font-size:12pt;color:#555;'>Seleccione una opción del menú lateral.</span>" +
                "</center></html>", SwingConstants.CENTER);
        pnlContenido.add(lblBienvenida, BorderLayout.CENTER);

        add(pnlTop,         BorderLayout.NORTH);
        add(pnlMenu,        BorderLayout.WEST);
        add(pnlContenido,   BorderLayout.CENTER);
    }

    private JLabel seccion(String texto) {
        JLabel l = new JLabel("  " + texto);
        l.setFont(new Font("Segoe UI", Font.BOLD, 10));
        l.setForeground(new Color(255, 180, 180));
        l.setPreferredSize(new Dimension(210, 28));
        l.setMaximumSize(new Dimension(Integer.MAX_VALUE, 28));
        l.setBorder(BorderFactory.createEmptyBorder(10, 8, 2, 0));
        return l;
    }

    private JButton botonMenu(String texto, Runnable accion) {
        JButton btn = new JButton(texto);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setForeground(Color.WHITE);
        btn.setBackground(Estilos.ROJO_OSCURO);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setBorder(BorderFactory.createEmptyBorder(9, 16, 9, 8));
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(true);
        btn.setOpaque(true);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        btn.addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) {
                btn.setBackground(Estilos.ROJO_UTA);
                btn.setForeground(Color.WHITE);
            }
            @Override public void mouseExited (MouseEvent e) {
                btn.setBackground(Estilos.ROJO_OSCURO);
                btn.setForeground(Color.WHITE);
            }
        });
        btn.addActionListener(e -> accion.run());
        return btn;
    }

    private void abrir(JPanel panel) {
        pnlContenido.removeAll();
        pnlContenido.add(panel, BorderLayout.CENTER);
        pnlContenido.revalidate();
        pnlContenido.repaint();
    }

    private void cerrarSesion() {
        int op = JOptionPane.showConfirmDialog(this,
                "¿Desea cerrar la sesión?", "Cerrar Sesión",
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (op == JOptionPane.YES_OPTION) {
            Sesion.getInstance().cerrar();
            new FrmLogin().setVisible(true);
            dispose();
        }
    }

    private void iniciarReloj() {
        Timer t = new Timer(1000, e -> {
            String hora = LocalDateTime.now()
                    .format(DateTimeFormatter.ofPattern("dd/MM/yyyy  HH:mm:ss"));
            lblReloj.setText(hora + "   ");
        });
        t.start();
    }
}
