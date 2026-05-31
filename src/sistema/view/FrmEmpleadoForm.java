package sistema.view;

import sistema.dao.EmpleadoDAO;
import sistema.dao.UsuarioDAO;
import sistema.model.Empleado;
import sistema.model.Usuario;
import sistema.util.Estilos;
import sistema.util.Utilidades;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;

/**
 * Formulario para registrar o modificar un empleado.
 * Puede usarse como panel embebido o dentro de un JDialog.
 */
public class FrmEmpleadoForm extends JPanel {

    private Empleado empleado;   // null = nuevo

    private JTextField   jtxtCedula, jtxtNombres, jtxtApellidos;
    private JTextField   jtxtCorreo, jtxtTelefono, jtxtCargo;
    private JComboBox<String> jcboTipo;
    private JTextField   jtxtFechaIngreso;
    // Cuenta de acceso
    private JCheckBox    jchkCrearUsuario;
    private JTextField   jtxtUsername;
    private JPasswordField jtxtPassUsuario;

    public FrmEmpleadoForm(Empleado emp) {
        this.empleado = emp;
        initComponents();
        if (emp != null) llenarFormulario(emp);
    }

    private void initComponents() {
        setLayout(new BorderLayout());
        setBackground(Estilos.BLANCO);

        // ── Cabecera ──
        JPanel pnlTop = new JPanel(new BorderLayout());
        pnlTop.setBackground(Estilos.ROJO_UTA);
        pnlTop.setBorder(BorderFactory.createEmptyBorder(10, 16, 10, 16));
        JLabel lbl = new JLabel(empleado == null ? "Registrar Nuevo Empleado" : "Modificar Empleado");
        lbl.setFont(Estilos.FUENTE_TITULO);
        lbl.setForeground(Estilos.BLANCO);
        pnlTop.add(lbl, BorderLayout.WEST);

        // ── Formulario ──
        JPanel pnlForm = new JPanel(new GridBagLayout());
        pnlForm.setBackground(Estilos.BLANCO);
        pnlForm.setBorder(BorderFactory.createEmptyBorder(16, 24, 16, 24));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill   = GridBagConstraints.HORIZONTAL;

        int fila = 0;

        // Cédula
        jtxtCedula = campo();
        agregarFila(pnlForm, gbc, fila++, "Cédula *:", jtxtCedula);

        // Nombres
        jtxtNombres = campo();
        agregarFila(pnlForm, gbc, fila++, "Nombres *:", jtxtNombres);

        // Apellidos
        jtxtApellidos = campo();
        agregarFila(pnlForm, gbc, fila++, "Apellidos *:", jtxtApellidos);

        // Correo
        jtxtCorreo = campo();
        agregarFila(pnlForm, gbc, fila++, "Correo:", jtxtCorreo);

        // Teléfono
        jtxtTelefono = campo();
        agregarFila(pnlForm, gbc, fila++, "Teléfono:", jtxtTelefono);

        // Cargo
        jtxtCargo = campo();
        agregarFila(pnlForm, gbc, fila++, "Cargo:", jtxtCargo);

        // Tipo jornada
        jcboTipo = new JComboBox<>(new String[]{"COMPLETO","PARCIAL"});
        jcboTipo.setFont(Estilos.FUENTE_NORMAL);
        agregarFila(pnlForm, gbc, fila++, "Tipo Jornada *:", jcboTipo);

        // Fecha ingreso
        jtxtFechaIngreso = campo();
        jtxtFechaIngreso.setText(LocalDate.now().toString());
        agregarFila(pnlForm, gbc, fila++, "Fecha Ingreso (AAAA-MM-DD):", jtxtFechaIngreso);

        // ── Sección cuenta de acceso ──
        JSeparator sep = new JSeparator();
        sep.setForeground(Estilos.GRIS_BORDE);
        gbc.gridx = 0; gbc.gridy = fila++; gbc.gridwidth = 2;
        pnlForm.add(sep, gbc);
        gbc.gridwidth = 1;

        jchkCrearUsuario = new JCheckBox("Crear cuenta de acceso para este empleado");
        jchkCrearUsuario.setFont(Estilos.FUENTE_NORMAL);
        jchkCrearUsuario.setBackground(Estilos.BLANCO);
        gbc.gridx = 0; gbc.gridy = fila++; gbc.gridwidth = 2;
        pnlForm.add(jchkCrearUsuario, gbc);
        gbc.gridwidth = 1;

        jtxtUsername = campo();
        jtxtUsername.setEditable(false);
        agregarFila(pnlForm, gbc, fila++, "Usuario (cédula):", jtxtUsername);

        jtxtPassUsuario = new JPasswordField();
        jtxtPassUsuario.setEnabled(false);
        Estilos.estilizarCampo(jtxtPassUsuario);
        agregarFila(pnlForm, gbc, fila++, "Contraseña:", jtxtPassUsuario);

        jchkCrearUsuario.addActionListener(e -> {
            boolean sel = jchkCrearUsuario.isSelected();
            jtxtPassUsuario.setEnabled(sel);
            sincronizarUsuarioConCedula();
        });

        jtxtCedula.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) { sincronizarUsuarioConCedula(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { sincronizarUsuarioConCedula(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { sincronizarUsuarioConCedula(); }
        });

        // ── Botones ──
        JPanel pnlBtns = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 12));
        pnlBtns.setBackground(Estilos.BLANCO);

        JButton jbtnGuardar  = new JButton("💾  Guardar");
        JButton jbtnCancelar = new JButton("Cancelar");
        Estilos.estilizarBotonPrimario(jbtnGuardar);
        Estilos.estilizarBotonSecundario(jbtnCancelar);
        jbtnGuardar.setPreferredSize(new Dimension(140, 36));
        jbtnCancelar.setPreferredSize(new Dimension(110, 36));

        pnlBtns.add(jbtnGuardar);
        pnlBtns.add(jbtnCancelar);

        add(pnlTop,  BorderLayout.NORTH);
        add(new JScrollPane(pnlForm), BorderLayout.CENTER);
        add(pnlBtns, BorderLayout.SOUTH);

        jbtnGuardar.addActionListener(e -> guardar());
        jbtnCancelar.addActionListener(e -> cerrar());
    }

    private JTextField campo() {
        JTextField tf = new JTextField(22);
        Estilos.estilizarCampo(tf);
        return tf;
    }

    private void agregarFila(JPanel p, GridBagConstraints gbc, int fila,
                              String etiqueta, Component comp) {
        JLabel l = new JLabel(etiqueta);
        l.setFont(Estilos.FUENTE_NORMAL);
        gbc.gridx = 0; gbc.gridy = fila; gbc.weightx = 0.3;
        p.add(l, gbc);
        gbc.gridx = 1; gbc.weightx = 0.7;
        p.add(comp, gbc);
    }

    private void llenarFormulario(Empleado e) {
        jtxtCedula.setText(e.getCedula());
        jtxtNombres.setText(e.getNombres());
        jtxtApellidos.setText(e.getApellidos());
        jtxtCorreo.setText(e.getCorreo() != null ? e.getCorreo() : "");
        jtxtTelefono.setText(e.getTelefono() != null ? e.getTelefono() : "");
        jtxtCargo.setText(e.getCargo() != null ? e.getCargo() : "");
        jcboTipo.setSelectedItem(e.getTipoJornada().name());
        jtxtFechaIngreso.setText(e.getFechaIngreso() != null ? e.getFechaIngreso().toString() : "");
        jchkCrearUsuario.setVisible(false);
        jtxtUsername.setVisible(false);
        jtxtPassUsuario.setVisible(false);
    }

    private void guardar() {
        // Validaciones básicas
        String cedula    = jtxtCedula.getText().trim();
        String nombres   = jtxtNombres.getText().trim();
        String apellidos = jtxtApellidos.getText().trim();

        if (cedula.isEmpty() || nombres.isEmpty() || apellidos.isEmpty()) {
            alerta("Los campos marcados con * son obligatorios."); return;
        }
        if (!Utilidades.validarCedula(cedula)) {
            alerta("La cédula ingresada no es válida."); return;
        }

        LocalDate fi;
        try { fi = LocalDate.parse(jtxtFechaIngreso.getText().trim()); }
        catch (Exception ex) { alerta("Fecha de ingreso inválida. Use AAAA-MM-DD."); return; }

        EmpleadoDAO dao = new EmpleadoDAO();
        try {
            // Verificar cédula duplicada solo en inserción
            if (empleado == null && dao.existeCedula(cedula)) {
                alerta("Ya existe un empleado con esa cédula."); return;
            }

            Empleado e = empleado != null ? empleado : new Empleado();
            e.setCedula(cedula);
            e.setNombres(nombres);
            e.setApellidos(apellidos);
            e.setCorreo(jtxtCorreo.getText().trim());
            e.setTelefono(jtxtTelefono.getText().trim());
            e.setCargo(jtxtCargo.getText().trim());
            e.setTipoJornada(Empleado.TipoJornada.valueOf((String) jcboTipo.getSelectedItem()));
            e.setFechaIngreso(fi);
            e.setActivo(true);

            if (empleado == null) {
                String uname = cedula;
                String upass = jchkCrearUsuario.isSelected()
                        ? new String(jtxtPassUsuario.getPassword())
                        : cedula;
                if (uname.isEmpty() || upass.isEmpty()) {
                    alerta("Ingrese usuario y contraseña para la cuenta de acceso."); return;
                }
                UsuarioDAO uDao = new UsuarioDAO();
                if (uDao.existeUsername(uname)) {
                    alerta("Ya existe un usuario con esa cédula."); return;
                }
                Usuario u = new Usuario();
                u.setUsername(uname);
                u.setPasswordHash(upass);
                u.setPerfil(Usuario.Perfil.EMPLEADO);
                int idU = uDao.insertar(u);
                e.setIdUsuario(idU);
            }

            if (empleado == null) {
                dao.insertar(e);
                JOptionPane.showMessageDialog(this, "Empleado registrado correctamente.",
                        "Éxito", JOptionPane.INFORMATION_MESSAGE);
            } else {
                dao.actualizar(e);
                JOptionPane.showMessageDialog(this, "Empleado actualizado correctamente.",
                        "Éxito", JOptionPane.INFORMATION_MESSAGE);
            }
            cerrar();
        } catch (Exception ex) {
            alerta("Error al guardar: " + ex.getMessage());
            ex.printStackTrace();
        }
    }

    private void alerta(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Aviso", JOptionPane.WARNING_MESSAGE);
    }

    private void cerrar() {
        Window w = SwingUtilities.getWindowAncestor(this);
        if (w instanceof JDialog) {
            w.dispose();
        } else {
            limpiarFormulario();
        }
    }

    private void sincronizarUsuarioConCedula() {
        jtxtUsername.setText(jtxtCedula.getText().trim());
    }

    private void limpiarFormulario() {
        if (empleado != null) return;
        jtxtCedula.setText("");
        jtxtNombres.setText("");
        jtxtApellidos.setText("");
        jtxtCorreo.setText("");
        jtxtTelefono.setText("");
        jtxtCargo.setText("");
        jtxtFechaIngreso.setText(LocalDate.now().toString());
        jtxtUsername.setText("");
        jtxtPassUsuario.setText("");
        jchkCrearUsuario.setSelected(false);
        jtxtPassUsuario.setEnabled(false);
    }
}
