package sistema.view;

import org.opencv.core.Core;
import org.opencv.core.Mat;
import org.opencv.core.MatOfRect;
import org.opencv.core.Rect;
import org.opencv.core.Size;
import org.opencv.imgcodecs.Imgcodecs;
import org.opencv.imgproc.Imgproc;
import org.opencv.objdetect.CascadeClassifier;
import org.opencv.videoio.VideoCapture;
import sistema.dao.AsistenciaDAO;
import sistema.dao.EmpleadoDAO;
import sistema.model.Asistencia;
import sistema.model.Empleado;
import sistema.util.Estilos;
import sistema.util.ReconocimientoFacialUtil;
import sistema.util.Sesion;
import sistema.util.Utilidades;

import javax.swing.*;
import java.awt.*;
import java.io.File;
import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public class FrmRegistroAsistencia extends JPanel {

    private JTextField jtxtCedula;
    private JLabel lblNombre;
    private JLabel lblTipo;
    private JLabel lblFecha;
    private JLabel lblHora;
    private JLabel lblEstado;
    private JLabel lblMensaje;
    private JButton jbtnReconocer;
    private JButton btnEntrada;
    private JButton btnSalidaAlmuerzo;
    private JButton btnRegresoAlmuerzo;
    private JButton btnSalidaFinal;
    private JPanel pnlDatos;

    private Empleado empleadoActual;
    private Asistencia asistenciaActual;

    public FrmRegistroAsistencia() {
        initComponents();
        iniciarReloj();
    }

    private void initComponents() {
        setLayout(new BorderLayout());
        setBackground(Estilos.BLANCO);

        JPanel pnlTop = new JPanel(new BorderLayout());
        pnlTop.setBackground(Estilos.ROJO_UTA);
        pnlTop.setBorder(BorderFactory.createEmptyBorder(10, 16, 10, 16));

        JLabel lblTitulo = new JLabel("Registro de Asistencia");
        lblTitulo.setFont(Estilos.FUENTE_TITULO);
        lblTitulo.setForeground(Estilos.BLANCO);
        pnlTop.add(lblTitulo, BorderLayout.WEST);

        lblHora = new JLabel("", SwingConstants.RIGHT);
        lblHora.setFont(Estilos.FUENTE_NORMAL);
        lblHora.setForeground(Estilos.BLANCO);
        pnlTop.add(lblHora, BorderLayout.EAST);

        JPanel pnlBuscar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        pnlBuscar.setBackground(Estilos.GRIS_FONDO);
        pnlBuscar.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Estilos.GRIS_BORDE));

        pnlBuscar.add(etiqueta("Cédula:"));
        jtxtCedula = new JTextField(14);
        Estilos.estilizarCampo(jtxtCedula);
        if (!Sesion.getInstance().isAdmin()) {
            jtxtCedula.setText(obtenerCedulaSesion());
            jtxtCedula.setEditable(false);
        }
        pnlBuscar.add(jtxtCedula);

        JButton btnBuscar = new JButton("Buscar");
        Estilos.estilizarBotonPrimario(btnBuscar);
        pnlBuscar.add(btnBuscar);

        jbtnReconocer = new JButton("Reconocer Rostro");
        Estilos.estilizarBotonSecundario(jbtnReconocer);
        pnlBuscar.add(jbtnReconocer);

        pnlDatos = new JPanel(new GridBagLayout());
        pnlDatos.setBackground(Estilos.BLANCO);
        pnlDatos.setBorder(BorderFactory.createEmptyBorder(28, 36, 20, 36));
        pnlDatos.setVisible(false);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(7, 7, 7, 7);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        lblNombre = dato("");
        lblTipo = dato("");
        lblFecha = dato(LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));
        lblEstado = dato("");
        lblMensaje = new JLabel(" ", SwingConstants.CENTER);
        lblMensaje.setFont(Estilos.FUENTE_NORMAL);

        int f = 0;
        agregarFila(gbc, f++, "Empleado:", lblNombre);
        agregarFila(gbc, f++, "Tipo:", lblTipo);
        agregarFila(gbc, f++, "Fecha:", lblFecha);
        agregarFila(gbc, f++, "Estado:", lblEstado);

        JPanel pnlBotones = new JPanel(new FlowLayout(FlowLayout.CENTER, 14, 4));
        pnlBotones.setBackground(Estilos.BLANCO);
        btnEntrada = new JButton("Registrar Entrada");
        btnSalidaAlmuerzo = new JButton("Salida Almuerzo");
        btnRegresoAlmuerzo = new JButton("Regreso Almuerzo");
        btnSalidaFinal = new JButton("Salida Final");
        Estilos.estilizarBotonPrimario(btnEntrada);
        Estilos.estilizarBotonSecundario(btnSalidaAlmuerzo);
        Estilos.estilizarBotonSecundario(btnRegresoAlmuerzo);
        Estilos.estilizarBotonSecundario(btnSalidaFinal);
        pnlBotones.add(btnEntrada);
        pnlBotones.add(btnSalidaAlmuerzo);
        pnlBotones.add(btnRegresoAlmuerzo);
        pnlBotones.add(btnSalidaFinal);

        gbc.gridx = 0;
        gbc.gridy = f++;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        pnlDatos.add(pnlBotones, gbc);

        gbc.gridy = f;
        pnlDatos.add(lblMensaje, gbc);

        JPanel pnlCentro = new JPanel(new BorderLayout());
        pnlCentro.setBackground(Estilos.BLANCO);
        pnlCentro.add(pnlBuscar, BorderLayout.NORTH);
        pnlCentro.add(pnlDatos, BorderLayout.CENTER);

        add(pnlTop, BorderLayout.NORTH);
        add(pnlCentro, BorderLayout.CENTER);

        btnBuscar.addActionListener(e -> buscarEmpleado());
        jtxtCedula.addActionListener(e -> buscarEmpleado());
        jbtnReconocer.addActionListener(e -> reconocerRostro());
        btnEntrada.addActionListener(e -> registrarEntrada());
        btnSalidaAlmuerzo.addActionListener(e -> registrarSalidaAlmuerzo());
        btnRegresoAlmuerzo.addActionListener(e -> registrarRegresoAlmuerzo());
        btnSalidaFinal.addActionListener(e -> registrarSalidaFinal());
    }

    private void buscarEmpleado() {
        String cedula = jtxtCedula.getText().trim();
        if (cedula.isEmpty()) {
            mensaje("Ingrese la cédula.", Color.RED);
            return;
        }

        try {
            empleadoActual = new EmpleadoDAO().buscarPorCedula(cedula);
            if (empleadoActual == null || !empleadoActual.isActivo()) {
                pnlDatos.setVisible(false);
                mensaje("Empleado no encontrado o inactivo.", Color.RED);
                return;
            }

            asistenciaActual = new AsistenciaDAO()
                    .obtenerDelDia(empleadoActual.getIdEmpleado(), LocalDate.now());

            lblNombre.setText(empleadoActual.getNombreCompleto());
            lblTipo.setText(empleadoActual.getTipoJornada().name());
            actualizarEstado();
            pnlDatos.setVisible(true);
            pnlDatos.revalidate();
        } catch (Exception ex) {
            mensaje("Error al buscar: " + ex.getMessage(), Color.RED);
        }
    }

    private void reconocerRostro() {
        jbtnReconocer.setEnabled(false);
        mensaje("Reconociendo rostro, mire a la cámara...", Estilos.ROJO_UTA);

        SwingWorker<Empleado, Void> worker = new SwingWorker<Empleado, Void>() {
            @Override
            protected Empleado doInBackground() throws Exception {
                cargarOpenCV();

                String rutaClasificador = new File("recursos/clasificadores/haarcascade_frontalface_default.xml")
                        .getAbsolutePath();
                CascadeClassifier clasificador = new CascadeClassifier(rutaClasificador);
                if (clasificador.empty()) {
                    throw new Exception("No se pudo cargar el clasificador facial.");
                }

                VideoCapture camara = new VideoCapture(0);
                if (!camara.isOpened()) {
                    throw new Exception("No se pudo abrir la cámara.");
                }

                File temporal = new File("recursos/rostros/rostro_temporal.png");
                Mat frame = new Mat();
                Mat gris = new Mat();
                boolean capturado = false;

                try {
                    for (int i = 0; i < 120; i++) {
                        if (!camara.read(frame) || frame.empty()) {
                            Thread.sleep(40);
                            continue;
                        }

                        Imgproc.cvtColor(frame, gris, Imgproc.COLOR_BGR2GRAY);
                        MatOfRect rostros = new MatOfRect();
                        clasificador.detectMultiScale(gris, rostros, 1.2, 5, 0,
                                new Size(90, 90), new Size());

                        Rect[] detectados = rostros.toArray();
                        if (detectados.length > 0) {
                            Mat rostro = new Mat(gris, detectados[0]);
                            Imgproc.resize(rostro, rostro, new Size(160, 160));
                            temporal.getParentFile().mkdirs();
                            Imgcodecs.imwrite(temporal.getAbsolutePath(), rostro);
                            capturado = true;
                            break;
                        }

                        Thread.sleep(40);
                    }
                } finally {
                    camara.release();
                }

                if (!capturado) {
                    throw new Exception("No se detectó un rostro.");
                }

                ReconocimientoFacialUtil.Resultado resultado =
                        ReconocimientoFacialUtil.reconocer(temporal.getAbsolutePath());
                if (resultado.getConfianza() > 95) {
                    throw new Exception("Rostro no reconocido con suficiente confianza.");
                }

                Empleado emp = new EmpleadoDAO().buscarPorId(resultado.getIdEmpleado());
                if (emp == null || !emp.isActivo()) {
                    throw new Exception("El rostro pertenece a un empleado inexistente o inactivo.");
                }
                return emp;
            }

            @Override
            protected void done() {
                jbtnReconocer.setEnabled(true);
                try {
                    empleadoActual = get();
                    jtxtCedula.setText(empleadoActual.getCedula());
                    buscarEmpleado();
                    mensaje("Rostro reconocido: " + empleadoActual.getNombreCompleto(), Estilos.VERDE_OK);
                } catch (Exception ex) {
                    Throwable causa = ex.getCause() != null ? ex.getCause() : ex;
                    mensaje("No se pudo reconocer: " + causa.getMessage(), Color.RED);
                }
            }
        };
        worker.execute();
    }

    private void registrarEntrada() {
        if (empleadoActual == null) {
            mensaje("Busque un empleado primero.", Color.RED);
            return;
        }
        if (asistenciaActual != null) {
            mensaje("Ya existe una entrada registrada para hoy.", Color.RED);
            return;
        }

        LocalTime hora = LocalTime.now().withSecond(0).withNano(0);
        if (hora.isAfter(Asistencia.HORA_SALIDA_TARDE)) {
            mensaje("No se puede registrar entrada después de las 17:00.", Color.RED);
            return;
        }
        if (empleadoActual.getTipoJornada() == Empleado.TipoJornada.PARCIAL && !estaEnFranjaLaboral(hora)) {
            mensaje("Tiempo parcial solo registra dentro de 08:00-13:00 o 14:00-17:00.", Color.RED);
            return;
        }

        int atraso = empleadoActual.getTipoJornada() == Empleado.TipoJornada.COMPLETO
                ? Utilidades.calcularAtrasoEmpresa(hora)
                : 0;
        try {
            new AsistenciaDAO().registrarEntrada(
                    empleadoActual.getIdEmpleado(), LocalDate.now(), hora, atraso);
            asistenciaActual = new AsistenciaDAO()
                    .obtenerDelDia(empleadoActual.getIdEmpleado(), LocalDate.now());
            actualizarEstado();
            mensaje("Entrada registrada a las " + Utilidades.formatHora(hora) + ".", Estilos.VERDE_OK);
        } catch (Exception ex) {
            mensaje("No se pudo registrar la entrada: " + ex.getMessage(), Color.RED);
        }
    }

    private void registrarSalidaAlmuerzo() {
        if (empleadoActual == null) {
            mensaje("Busque un empleado primero.", Color.RED);
            return;
        }
        if (asistenciaActual == null) {
            mensaje("Primero debe registrar la entrada.", Color.RED);
            return;
        }
        if (asistenciaActual.getSalidaManana() != null) {
            mensaje("Ya registró la salida al almuerzo.", Color.RED);
            return;
        }
        if (asistenciaActual.getSalidaTarde() != null) {
            mensaje("La jornada ya tiene salida final registrada.", Color.RED);
            return;
        }

        LocalTime hora = LocalTime.now().withSecond(0).withNano(0);
        LocalTime entrada = asistenciaActual.getEntradaManana();
        if (!hora.isAfter(entrada)) {
            mensaje("La salida al almuerzo debe ser posterior a la entrada.", Color.RED);
            return;
        }

        try {
            new AsistenciaDAO().registrarSalidaAlmuerzo(asistenciaActual.getIdAsistencia(), hora);
            recargarAsistencia();
            actualizarEstado();
            mensaje("Salida al almuerzo registrada a las " + Utilidades.formatHora(hora) + ".", Estilos.VERDE_OK);
        } catch (Exception ex) {
            mensaje("No se pudo registrar la salida al almuerzo: " + ex.getMessage(), Color.RED);
        }
    }

    private void registrarRegresoAlmuerzo() {
        if (empleadoActual == null) {
            mensaje("Busque un empleado primero.", Color.RED);
            return;
        }
        if (asistenciaActual == null || asistenciaActual.getSalidaManana() == null) {
            mensaje("Primero debe registrar la salida al almuerzo.", Color.RED);
            return;
        }
        if (asistenciaActual.getEntradaTarde() != null) {
            mensaje("Ya registró el regreso del almuerzo.", Color.RED);
            return;
        }
        if (asistenciaActual.getSalidaTarde() != null) {
            mensaje("La jornada ya tiene salida final registrada.", Color.RED);
            return;
        }

        LocalTime hora = LocalTime.now().withSecond(0).withNano(0);
        if (!hora.isAfter(asistenciaActual.getSalidaManana())) {
            mensaje("El regreso debe ser posterior a la salida al almuerzo.", Color.RED);
            return;
        }

        int atraso = empleadoActual.getTipoJornada() == Empleado.TipoJornada.COMPLETO
                ? Utilidades.calcularAtrasoEmpresa(asistenciaActual.getEntradaManana(), hora)
                : 0;

        try {
            new AsistenciaDAO().registrarRegresoAlmuerzo(asistenciaActual, hora, atraso);
            recargarAsistencia();
            actualizarEstado();
            mensaje("Regreso del almuerzo registrado a las " + Utilidades.formatHora(hora) + ".", Estilos.VERDE_OK);
        } catch (Exception ex) {
            mensaje("No se pudo registrar el regreso: " + ex.getMessage(), Color.RED);
        }
    }

    private void registrarSalidaFinal() {
        if (empleadoActual == null) {
            mensaje("Busque un empleado primero.", Color.RED);
            return;
        }
        if (asistenciaActual == null) {
            mensaje("Primero debe registrar la entrada.", Color.RED);
            return;
        }
        if (asistenciaActual.getSalidaTarde() != null) {
            mensaje("Ya existe una salida final registrada para hoy.", Color.RED);
            return;
        }

        LocalTime salida = LocalTime.now().withSecond(0).withNano(0);
        LocalTime entrada = asistenciaActual.getEntradaManana();
        if (!salida.isAfter(entrada)) {
            mensaje("La salida final debe ser posterior a la entrada.", Color.RED);
            return;
        }

        if (empleadoActual.getTipoJornada() == Empleado.TipoJornada.PARCIAL
                && minutosTrabajados(entrada, asistenciaActual.getSalidaManana(),
                        asistenciaActual.getEntradaTarde(), salida) > 480) {
            mensaje("Tiempo parcial no puede superar 8 horas diarias.", Color.RED);
            return;
        }

        BigDecimal horas = Utilidades.calcularHorasEmpresa(
                entrada, asistenciaActual.getSalidaManana(), asistenciaActual.getEntradaTarde(), salida);
        int atraso = 0;
        int salidaAnticipada = 0;
        if (empleadoActual.getTipoJornada() == Empleado.TipoJornada.COMPLETO) {
            atraso = Utilidades.calcularAtrasoEmpresa(entrada, asistenciaActual.getEntradaTarde());
            salidaAnticipada = Utilidades.calcularSalidaAnticipadaEmpresa(
                    asistenciaActual.getSalidaManana(), salida);
        }

        try {
            new AsistenciaDAO().registrarSalidaFinal(asistenciaActual, salida, horas, atraso, salidaAnticipada);
            recargarAsistencia();
            actualizarEstado();
            mensaje("Salida registrada a las " + Utilidades.formatHora(salida)
                    + ". Horas: " + horas + ".", Estilos.VERDE_OK);
        } catch (Exception ex) {
            mensaje("No se pudo registrar la salida: " + ex.getMessage(), Color.RED);
        }
    }

    private void actualizarEstado() {
        if (asistenciaActual == null) {
            lblEstado.setText("Sin entrada registrada");
            btnEntrada.setEnabled(true);
            btnSalidaAlmuerzo.setEnabled(false);
            btnRegresoAlmuerzo.setEnabled(false);
            btnSalidaFinal.setEnabled(false);
            return;
        }

        if (asistenciaActual.getSalidaTarde() != null) {
            lblEstado.setText("Entrada: " + Utilidades.formatHora(asistenciaActual.getEntradaManana())
                    + " | Almuerzo: " + Utilidades.formatHora(asistenciaActual.getSalidaManana())
                    + " - " + Utilidades.formatHora(asistenciaActual.getEntradaTarde())
                    + " | Salida: " + Utilidades.formatHora(asistenciaActual.getSalidaTarde())
                    + " | Horas: " + asistenciaActual.getHorasTrabajadas());
            btnEntrada.setEnabled(false);
            btnSalidaAlmuerzo.setEnabled(false);
            btnRegresoAlmuerzo.setEnabled(false);
            btnSalidaFinal.setEnabled(false);
            return;
        }

        String texto = "Entrada: " + Utilidades.formatHora(asistenciaActual.getEntradaManana());
        if (asistenciaActual.getSalidaManana() != null) {
            texto += " | Sale almuerzo: " + Utilidades.formatHora(asistenciaActual.getSalidaManana());
        }
        if (asistenciaActual.getEntradaTarde() != null) {
            texto += " | Regresa almuerzo: " + Utilidades.formatHora(asistenciaActual.getEntradaTarde());
        }
        texto += " | Falta salida final";
        lblEstado.setText(texto);

        btnEntrada.setEnabled(false);
        btnSalidaAlmuerzo.setEnabled(asistenciaActual.getSalidaManana() == null);
        btnRegresoAlmuerzo.setEnabled(asistenciaActual.getSalidaManana() != null
                && asistenciaActual.getEntradaTarde() == null);
        btnSalidaFinal.setEnabled(true);
    }

    private boolean estaEnFranjaLaboral(LocalTime hora) {
        return (!hora.isBefore(LocalTime.of(8, 0)) && !hora.isAfter(LocalTime.of(13, 0)))
                || (!hora.isBefore(LocalTime.of(14, 0)) && !hora.isAfter(LocalTime.of(17, 0)));
    }

    private long minutosTrabajados(LocalTime entrada, LocalTime salidaAlmuerzo,
                                   LocalTime regresoAlmuerzo, LocalTime salidaFinal) {
        long minutos;
        if (salidaAlmuerzo != null && regresoAlmuerzo != null) {
            minutos = Duration.between(entrada, salidaAlmuerzo).toMinutes()
                    + Duration.between(regresoAlmuerzo, salidaFinal).toMinutes();
        } else {
            minutos = Duration.between(entrada, salidaFinal).toMinutes();
        }
        if (salidaAlmuerzo == null && entrada.isBefore(LocalTime.of(13, 0))
                && salidaFinal.isAfter(LocalTime.of(14, 0))) {
            minutos -= 60;
        }
        return minutos;
    }

    private void recargarAsistencia() throws Exception {
        asistenciaActual = new AsistenciaDAO()
                .obtenerDelDia(empleadoActual.getIdEmpleado(), LocalDate.now());
    }

    private void iniciarReloj() {
        Timer timer = new Timer(1000, e -> lblHora.setText(
                LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))
                        + "  "
                        + LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"))));
        timer.start();
    }

    private JLabel etiqueta(String texto) {
        JLabel label = new JLabel(texto);
        label.setFont(Estilos.FUENTE_NORMAL);
        return label;
    }

    private JLabel dato(String texto) {
        JLabel label = new JLabel(texto);
        label.setFont(Estilos.FUENTE_NORMAL);
        label.setForeground(Estilos.NEGRO_TEXTO);
        return label;
    }

    private void agregarFila(GridBagConstraints gbc, int fila, String texto, Component componente) {
        gbc.gridx = 0;
        gbc.gridy = fila;
        gbc.gridwidth = 1;
        gbc.weightx = 0.25;
        pnlDatos.add(etiqueta(texto), gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.75;
        pnlDatos.add(componente, gbc);
    }

    private void mensaje(String texto, Color color) {
        lblMensaje.setText(texto);
        lblMensaje.setForeground(color);
    }

    private void cargarOpenCV() {
        try {
            System.loadLibrary(Core.NATIVE_LIBRARY_NAME);
        } catch (UnsatisfiedLinkError ignored) {
            // Puede estar cargado previamente por otro módulo.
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
