package sistema.view;

import sistema.dao.AsistenciaDAO;
import sistema.dao.EmpleadoDAO;
import sistema.model.Asistencia;
import sistema.model.Empleado;
import sistema.util.Estilos;
import sistema.util.Sesion;
import sistema.util.Utilidades;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.time.LocalDate;

public class FrmConsultaEmpleado extends JPanel {

    private JTextField jtxtCedula;
    private JTextField jtxtFecha;
    private JTable tabla;
    private DefaultTableModel modelo;

    public FrmConsultaEmpleado() {
        initComponents();
    }

    private void initComponents() {
        setLayout(new BorderLayout());
        setBackground(Estilos.BLANCO);

        JPanel pnlTop = new JPanel(new BorderLayout());
        pnlTop.setBackground(Estilos.ROJO_UTA);
        pnlTop.setBorder(BorderFactory.createEmptyBorder(10, 16, 10, 16));
        JLabel titulo = new JLabel("Consulta de Mis Asistencias");
        titulo.setFont(Estilos.FUENTE_TITULO);
        titulo.setForeground(Estilos.BLANCO);
        pnlTop.add(titulo, BorderLayout.WEST);

        JPanel filtros = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        filtros.setBackground(Estilos.GRIS_FONDO);
        filtros.add(new JLabel("Cédula:"));
        jtxtCedula = new JTextField(obtenerCedulaSesion(), 12);
        jtxtCedula.setEditable(false);
        Estilos.estilizarCampo(jtxtCedula);
        filtros.add(jtxtCedula);

        filtros.add(new JLabel("Fecha (AAAA-MM-DD):"));
        jtxtFecha = new JTextField(LocalDate.now().toString(), 12);
        Estilos.estilizarCampo(jtxtFecha);
        filtros.add(jtxtFecha);

        JButton jbtnConsultar = new JButton("Consultar");
        Estilos.estilizarBotonPrimario(jbtnConsultar);
        filtros.add(jbtnConsultar);

        modelo = new DefaultTableModel(
                new Object[]{"Fecha", "Entrada", "Salida", "Horas", "Atraso", "Salida ant.", "Descuento"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tabla = new JTable(modelo);
        tabla.setRowHeight(24);
        tabla.setFont(Estilos.FUENTE_NORMAL);
        JTableHeader h = tabla.getTableHeader();
        h.setBackground(Estilos.ROJO_UTA);
        h.setForeground(Estilos.BLANCO);

        JPanel centro = new JPanel(new BorderLayout());
        centro.add(filtros, BorderLayout.NORTH);
        centro.add(new JScrollPane(tabla), BorderLayout.CENTER);

        add(pnlTop, BorderLayout.NORTH);
        add(centro, BorderLayout.CENTER);

        jbtnConsultar.addActionListener(e -> consultar());
        jtxtFecha.addActionListener(e -> consultar());
    }

    private void consultar() {
        try {
            LocalDate fecha = LocalDate.parse(jtxtFecha.getText().trim());
            Asistencia a = new AsistenciaDAO().buscarPorCedulaYFecha(jtxtCedula.getText().trim(), fecha);
            modelo.setRowCount(0);
            if (a == null) {
                JOptionPane.showMessageDialog(this, "No hay asistencia registrada en esa fecha.");
                return;
            }
            modelo.addRow(new Object[]{
                    a.getFecha(),
                    Utilidades.formatHora(a.getEntradaManana()),
                    Utilidades.formatHora(a.getSalidaTarde()),
                    a.getHorasTrabajadas(),
                    a.getAtrasoMinutos(),
                    a.getSalidaAnticipadaMinutos(),
                    String.format("%.2f", a.calcularDescuento())
            });
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Revise la fecha ingresada.");
        }
    }

    private String obtenerCedulaSesion() {
        try {
            Empleado emp = new EmpleadoDAO()
                    .buscarPorUsuario(Sesion.getInstance().getUsuarioActual().getIdUsuario());
            if (emp != null) {
                return emp.getCedula();
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
        return Sesion.getInstance().getUsuarioActual().getUsername();
    }
}
