package sistema.view;

import sistema.dao.UsuarioDAO;
import sistema.model.Usuario;
import sistema.util.Estilos;
import sistema.util.Sesion;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

/**
 * Pantalla de inicio de sesión — colores UTA rojo/blanco.
 */
public class FrmLogin extends JFrame {

    private JTextField  txtUsuario;
    private JPasswordField txtPassword;
    private JButton     btnIngresar;
    private JLabel      lblMensaje;

    public FrmLogin() {
        initComponents();
    }

    private void initComponents() {
        setTitle("Sistema de Registro de Empleados — UTA");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(420, 480);
        setLocationRelativeTo(null);
        setResizable(false);
        getContentPane().setBackground(Estilos.BLANCO);

        // ── Panel cabecera ──
        JPanel pnlHeader = new JPanel(new BorderLayout());
        pnlHeader.setBackground(Estilos.ROJO_UTA);
        pnlHeader.setPreferredSize(new Dimension(420, 110));
        pnlHeader.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));

        JLabel lblLogo = new JLabel("UTA", SwingConstants.CENTER);
        lblLogo.setFont(new Font("Segoe UI", Font.BOLD, 48));
        lblLogo.setForeground(Estilos.BLANCO);

        JLabel lblInst = new JLabel("Universidad Técnica de Ambato", SwingConstants.CENTER);
        lblInst.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblInst.setForeground(new Color(255, 220, 220));

        JPanel pnlTextos = new JPanel(new GridLayout(2, 1));
        pnlTextos.setOpaque(false);
        pnlTextos.add(lblLogo);
        pnlTextos.add(lblInst);
        pnlHeader.add(pnlTextos, BorderLayout.CENTER);

        // ── Panel formulario ──
        JPanel pnlForm = new JPanel(new GridBagLayout());
        pnlForm.setBackground(Estilos.BLANCO);
        pnlForm.setBorder(BorderFactory.createEmptyBorder(30, 40, 30, 40));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(6, 0, 6, 0);

        JLabel lblTitulo = new JLabel("Inicio de Sesión", SwingConstants.CENTER);
        lblTitulo.setFont(Estilos.FUENTE_TITULO);
        lblTitulo.setForeground(Estilos.ROJO_UTA);
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        pnlForm.add(lblTitulo, gbc);

        // Usuario
        gbc.gridy = 1; gbc.gridwidth = 1;
        pnlForm.add(label("Usuario:"), gbc);
        txtUsuario = new JTextField(20);
        Estilos.estilizarCampo(txtUsuario);
        gbc.gridy = 2;
        pnlForm.add(txtUsuario, gbc);

        // Password
        gbc.gridy = 3;
        pnlForm.add(label("Contraseña:"), gbc);
        txtPassword = new JPasswordField(20);
        Estilos.estilizarCampo(txtPassword);
        gbc.gridy = 4;
        pnlForm.add(txtPassword, gbc);

        // Botón
        btnIngresar = new JButton("INGRESAR");
        Estilos.estilizarBotonPrimario(btnIngresar);
        btnIngresar.setPreferredSize(new Dimension(200, 38));
        gbc.gridy = 5; gbc.insets = new Insets(18, 0, 6, 0);
        pnlForm.add(btnIngresar, gbc);

        // Mensaje error
        lblMensaje = new JLabel(" ", SwingConstants.CENTER);
        lblMensaje.setFont(Estilos.FUENTE_PEQUENA);
        lblMensaje.setForeground(Estilos.ROJO_ERROR);
        gbc.gridy = 6; gbc.insets = new Insets(4, 0, 0, 0);
        pnlForm.add(lblMensaje, gbc);

        // ── Pie ──
        JLabel lblPie = new JLabel("Sistema de Asistencia v1.0", SwingConstants.CENTER);
        lblPie.setFont(Estilos.FUENTE_PEQUENA);
        lblPie.setForeground(Estilos.GRIS_BORDE);
        lblPie.setBorder(BorderFactory.createEmptyBorder(0, 0, 8, 0));

        setLayout(new BorderLayout());
        add(pnlHeader, BorderLayout.NORTH);
        add(pnlForm,   BorderLayout.CENTER);
        add(lblPie,    BorderLayout.SOUTH);

        // ── Eventos ──
        btnIngresar.addActionListener(e -> autenticar());
        txtPassword.addKeyListener(new KeyAdapter() {
            @Override public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) autenticar();
            }
        });
    }

    private JLabel label(String texto) {
        JLabel l = new JLabel(texto);
        l.setFont(Estilos.FUENTE_NORMAL);
        l.setForeground(Estilos.NEGRO_TEXTO);
        return l;
    }

    private void autenticar() {
        String user = txtUsuario.getText().trim();
        String pass = new String(txtPassword.getPassword());

        if (user.isEmpty() || pass.isEmpty()) {
            lblMensaje.setText("Ingrese usuario y contraseña.");
            return;
        }

        try {
            Usuario u = new UsuarioDAO().autenticar(user, pass);
            if (u != null) {
                Sesion.getInstance().iniciar(u);
                new FrmPrincipal().setVisible(true);
                dispose();
            } else {
                lblMensaje.setText("Credenciales incorrectas.");
                txtPassword.setText("");
            }
        } catch (Exception ex) {
            lblMensaje.setText("Error de conexión a la BD.");
            ex.printStackTrace();
        }
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) { /* usa LAF por defecto */ }
        SwingUtilities.invokeLater(() -> new FrmLogin().setVisible(true));
    }
}
