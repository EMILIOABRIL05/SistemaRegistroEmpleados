package sistema.view;

import sistema.dao.EmpleadoDAO;
import sistema.model.Empleado;
import sistema.util.Estilos;

import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Panel de listado de empleados con opciones de editar y eliminar.
 * Solo accesible para ADMIN.
 */
public class FrmEmpleados extends JPanel {

    private JTable tabla;
    private DefaultTableModel modelo;
    private JTextField txtBuscar;
    private List<Empleado> empleados;

    public FrmEmpleados() {
        initComponents();
        cargarDatos();
    }

    private void initComponents() {
        setLayout(new BorderLayout(0, 0));
        setBackground(Estilos.BLANCO);

        // ── Cabecera ──
        JPanel pnlTop = new JPanel(new BorderLayout());
        pnlTop.setBackground(Estilos.ROJO_UTA);
        pnlTop.setBorder(BorderFactory.createEmptyBorder(10, 16, 10, 16));

        JLabel lbl = new JLabel("Gestión de Empleados");
        lbl.setFont(Estilos.FUENTE_TITULO);
        lbl.setForeground(Estilos.BLANCO);
        pnlTop.add(lbl, BorderLayout.WEST);

        JPanel pnlBotones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        pnlBotones.setOpaque(false);

        txtBuscar = new JTextField(16);
        Estilos.estilizarCampo(txtBuscar);
        txtBuscar.setToolTipText("Buscar por nombre o cédula");

        JButton btnBuscar = new JButton("🔍 Buscar");
        Estilos.estilizarBotonSecundario(btnBuscar);
        btnBuscar.setBackground(Estilos.BLANCO);

        JButton btnNuevo = new JButton("➕ Nuevo");
        Estilos.estilizarBotonPrimario(btnNuevo);

        JButton btnRefrescar = new JButton("🔄");
        Estilos.estilizarBotonSecundario(btnRefrescar);
        btnRefrescar.setBackground(Estilos.BLANCO);

        pnlBotones.add(txtBuscar);
        pnlBotones.add(btnBuscar);
        pnlBotones.add(btnNuevo);
        pnlBotones.add(btnRefrescar);
        pnlTop.add(pnlBotones, BorderLayout.EAST);

        // ── Tabla ──
        String[] cols = {"ID","Cédula","Nombres","Apellidos","Cargo","Tipo Jornada","Activo"};
        modelo = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tabla = new JTable(modelo);
        tabla.setFont(Estilos.FUENTE_NORMAL);
        tabla.setRowHeight(26);
        tabla.setSelectionBackground(new Color(255, 220, 220));
        tabla.setSelectionForeground(Estilos.NEGRO_TEXTO);
        tabla.setGridColor(Estilos.GRIS_BORDE);
        tabla.setShowGrid(true);

        JTableHeader header = tabla.getTableHeader();
        header.setBackground(Estilos.ROJO_UTA);
        header.setForeground(Estilos.BLANCO);
        header.setFont(Estilos.FUENTE_SUBTIT);

        // Ocultar columna ID
        tabla.getColumnModel().getColumn(0).setMinWidth(0);
        tabla.getColumnModel().getColumn(0).setMaxWidth(0);

        JScrollPane scroll = new JScrollPane(tabla);
        scroll.setBorder(BorderFactory.createEmptyBorder());

        // ── Panel botones acción ──
        JPanel pnlAcciones = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        pnlAcciones.setBackground(Estilos.GRIS_FONDO);

        JButton btnEditar  = new JButton("✏️  Editar Empleado");
        JButton btnElim    = new JButton("🗑️  Eliminar Empleado");
        Estilos.estilizarBotonPrimario(btnEditar);
        Estilos.estilizarBotonSecundario(btnElim);
        btnElim.setForeground(Estilos.ROJO_ERROR);
        btnElim.setBorder(BorderFactory.createLineBorder(Estilos.ROJO_ERROR));

        pnlAcciones.add(btnEditar);
        pnlAcciones.add(btnElim);

        add(pnlTop,      BorderLayout.NORTH);
        add(scroll,      BorderLayout.CENTER);
        add(pnlAcciones, BorderLayout.SOUTH);

        // ── Eventos ──
        btnNuevo.addActionListener(e -> abrirFormulario(null));
        btnEditar.addActionListener(e -> editarSeleccionado());
        btnElim.addActionListener(e -> eliminarSeleccionado());
        btnBuscar.addActionListener(e -> filtrar(txtBuscar.getText().trim()));
        btnRefrescar.addActionListener(e -> cargarDatos());
        txtBuscar.addActionListener(e -> filtrar(txtBuscar.getText().trim()));
    }

    private void cargarDatos() {
        try {
            empleados = new EmpleadoDAO().listarTodos();
            poblarTabla(empleados);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error al cargar empleados: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void poblarTabla(List<Empleado> lista) {
        modelo.setRowCount(0);
        for (Empleado e : lista) {
            modelo.addRow(new Object[]{
                e.getIdEmpleado(),
                e.getCedula(),
                e.getNombres(),
                e.getApellidos(),
                e.getCargo(),
                e.getTipoJornada().name(),
                e.isActivo() ? "Activo" : "Inactivo"
            });
        }
    }

    private void filtrar(String texto) {
        if (texto.isEmpty()) { poblarTabla(empleados); return; }
        String t = texto.toLowerCase();
        List<Empleado> filtrados = empleados.stream()
                .filter(e -> e.getCedula().contains(t)
                          || e.getNombres().toLowerCase().contains(t)
                          || e.getApellidos().toLowerCase().contains(t))
                .collect(Collectors.toList());
        poblarTabla(filtrados);
    }

    private void abrirFormulario(Empleado emp) {
        // Abre el formulario en un diálogo
        FrmEmpleadoForm form = new FrmEmpleadoForm(emp);
        JDialog dlg = new JDialog((Frame) SwingUtilities.getWindowAncestor(this),
                emp == null ? "Nuevo Empleado" : "Editar Empleado", true);
        dlg.setContentPane(form);
        dlg.setSize(520, 540);
        dlg.setLocationRelativeTo(this);
        dlg.setVisible(true);
        cargarDatos();
    }

    private void editarSeleccionado() {
        int fila = tabla.getSelectedRow();
        if (fila < 0) { JOptionPane.showMessageDialog(this, "Seleccione un empleado."); return; }
        int id = (int) modelo.getValueAt(fila, 0);
        Empleado emp = empleados.stream()
                .filter(e -> e.getIdEmpleado() == id).findFirst().orElse(null);
        if (emp != null) abrirFormulario(emp);
    }

    private void eliminarSeleccionado() {
        int fila = tabla.getSelectedRow();
        if (fila < 0) { JOptionPane.showMessageDialog(this, "Seleccione un empleado."); return; }
        int id   = (int) modelo.getValueAt(fila, 0);
        String n = modelo.getValueAt(fila, 2) + " " + modelo.getValueAt(fila, 3);
        int op = JOptionPane.showConfirmDialog(this,
                "¿Eliminar (baja lógica) al empleado:\n" + n + "?",
                "Confirmar eliminación", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (op == JOptionPane.YES_OPTION) {
            try {
                new EmpleadoDAO().eliminar(id);
                JOptionPane.showMessageDialog(this, "Empleado eliminado correctamente.");
                cargarDatos();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
