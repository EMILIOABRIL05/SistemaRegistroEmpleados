package vista;

import controlador.ReconocimientoFacialManager;
import dao.EmpleadoDAO;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import modelo.Empleado;

public class FormRegistroRostro extends JFrame {
    private JTextField txtCedula;
    private JButton btnBuscarEmpleado;
    private JLabel lblNombreEmpleado;
    private JLabel lblCamara;
    private JButton btnIniciarCamara;
    private JButton btnCapturarMuestras;
    private JButton btnEntrenarModelo;
    private JButton btnDetenerCamara;
    private JButton btnVolver;
    private JLabel lblEstado;
    private final ReconocimientoFacialManager manager = new ReconocimientoFacialManager();

    public FormRegistroRostro() {
        initComponents();
    }

    private void initComponents() {
        setTitle("Registro facial");
        setSize(720, 520);
        setLocationRelativeTo(null);
        txtCedula = new JTextField(12);
        btnBuscarEmpleado = new JButton("Buscar");
        lblNombreEmpleado = new JLabel("Empleado no seleccionado");
        lblCamara = new JLabel("Vista previa de imagen", JLabel.CENTER);
        btnIniciarCamara = new JButton("Explicar modo");
        btnCapturarMuestras = new JButton("Seleccionar muestras");
        btnEntrenarModelo = new JButton("Entrenar modelo");
        btnDetenerCamara = new JButton("Detener camara");
        btnVolver = new JButton("Volver");
        lblEstado = new JLabel("Listo");
        JPanel arriba = new JPanel(new FlowLayout());
        arriba.add(new JLabel("Cedula:")); arriba.add(txtCedula); arriba.add(btnBuscarEmpleado); arriba.add(lblNombreEmpleado);
        JPanel abajo = new JPanel(new GridLayout(2, 1));
        JPanel botones = new JPanel(new FlowLayout());
        botones.add(btnIniciarCamara); botones.add(btnCapturarMuestras); botones.add(btnEntrenarModelo); botones.add(btnDetenerCamara); botones.add(btnVolver);
        abajo.add(botones); abajo.add(lblEstado);
        add(arriba, BorderLayout.NORTH);
        add(lblCamara, BorderLayout.CENTER);
        add(abajo, BorderLayout.SOUTH);
        btnBuscarEmpleado.addActionListener(e -> buscarEmpleado());
        btnIniciarCamara.addActionListener(e -> iniciarCamara());
        btnCapturarMuestras.addActionListener(e -> capturarMuestras());
        btnEntrenarModelo.addActionListener(e -> entrenarModelo());
        btnDetenerCamara.addActionListener(e -> { manager.detenerCamara(); lblEstado.setText("Modulo detenido"); });
        btnVolver.addActionListener(e -> { manager.detenerCamara(); dispose(); });
    }

    private void buscarEmpleado() {
        Empleado empleado = new EmpleadoDAO().buscarPorCedula(txtCedula.getText().trim());
        lblNombreEmpleado.setText(empleado == null ? "No encontrado" : empleado.getNombreCompleto());
    }

    private void iniciarCamara() {
        manager.iniciarCamara();
        lblEstado.setText("Modo por seleccion de imagenes activo");
    }

    private void capturarMuestras() {
        lblEstado.setText("Capturando muestras...");
        int cantidad = manager.capturarMuestras(txtCedula.getText().trim(), lblCamara, 25);
        lblEstado.setText("Muestras capturadas: " + cantidad);
        JOptionPane.showMessageDialog(this, "Muestras capturadas: " + cantidad);
    }

    private void entrenarModelo() {
        boolean ok = manager.entrenarModelo();
        lblEstado.setText(ok ? "Modelo entrenado" : "No se pudo entrenar el modelo");
        JOptionPane.showMessageDialog(this, ok ? "Modelo de comparacion entrenado." : "Revise las muestras seleccionadas.");
    }
}
