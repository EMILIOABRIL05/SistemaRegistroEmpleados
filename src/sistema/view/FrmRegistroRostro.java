package sistema.view;

import org.opencv.core.Core;
import org.opencv.core.Mat;
import org.opencv.core.MatOfByte;
import org.opencv.core.MatOfRect;
import org.opencv.core.Rect;
import org.opencv.core.Scalar;
import org.opencv.core.Size;
import org.opencv.imgcodecs.Imgcodecs;
import org.opencv.imgproc.Imgproc;
import org.opencv.objdetect.CascadeClassifier;
import org.opencv.videoio.VideoCapture;
import sistema.dao.EmpleadoDAO;
import sistema.dao.RostroDAO;
import sistema.model.Empleado;
import sistema.util.Estilos;
import sistema.util.ReconocimientoFacialUtil;

import javax.swing.*;
import java.awt.*;
import java.io.File;

public class FrmRegistroRostro extends JPanel {

    private JTextField jtxtCedula;
    private JLabel jlblEmpleado;
    private JLabel jlblCamara;
    private JLabel jlblMensaje;
    private JButton jbtnBuscar;
    private JButton jbtnCapturar;

    private Empleado empleadoActual;

    public FrmRegistroRostro() {
        initComponents();
    }

    private void initComponents() {
        setLayout(new BorderLayout());
        setBackground(Estilos.BLANCO);

        JPanel pnlTop = new JPanel(new BorderLayout());
        pnlTop.setBackground(Estilos.ROJO_UTA);
        pnlTop.setBorder(BorderFactory.createEmptyBorder(10, 16, 10, 16));
        JLabel titulo = new JLabel("Registro Facial de Empleado");
        titulo.setFont(Estilos.FUENTE_TITULO);
        titulo.setForeground(Estilos.BLANCO);
        pnlTop.add(titulo, BorderLayout.WEST);

        JPanel pnlBuscar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        pnlBuscar.setBackground(Estilos.GRIS_FONDO);
        pnlBuscar.add(new JLabel("Cédula:"));
        jtxtCedula = new JTextField(14);
        Estilos.estilizarCampo(jtxtCedula);
        pnlBuscar.add(jtxtCedula);

        jbtnBuscar = new JButton("Buscar");
        Estilos.estilizarBotonPrimario(jbtnBuscar);
        pnlBuscar.add(jbtnBuscar);

        jbtnCapturar = new JButton("Capturar Rostro");
        Estilos.estilizarBotonSecundario(jbtnCapturar);
        jbtnCapturar.setEnabled(false);
        pnlBuscar.add(jbtnCapturar);

        jlblEmpleado = new JLabel(" ");
        jlblEmpleado.setFont(Estilos.FUENTE_NORMAL);
        pnlBuscar.add(jlblEmpleado);

        jlblCamara = new JLabel("Cámara inactiva", SwingConstants.CENTER);
        jlblCamara.setPreferredSize(new Dimension(640, 430));
        jlblCamara.setBorder(BorderFactory.createLineBorder(Estilos.GRIS_BORDE));
        jlblCamara.setFont(Estilos.FUENTE_NORMAL);

        jlblMensaje = new JLabel("Busque un empleado y capture 25 muestras del rostro.", SwingConstants.CENTER);
        jlblMensaje.setFont(Estilos.FUENTE_NORMAL);
        jlblMensaje.setForeground(Estilos.ROJO_UTA);
        jlblMensaje.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        JPanel pnlCentro = new JPanel(new BorderLayout());
        pnlCentro.setBackground(Estilos.BLANCO);
        pnlCentro.add(pnlBuscar, BorderLayout.NORTH);
        pnlCentro.add(jlblCamara, BorderLayout.CENTER);
        pnlCentro.add(jlblMensaje, BorderLayout.SOUTH);

        add(pnlTop, BorderLayout.NORTH);
        add(pnlCentro, BorderLayout.CENTER);

        jbtnBuscar.addActionListener(e -> buscarEmpleado());
        jtxtCedula.addActionListener(e -> buscarEmpleado());
        jbtnCapturar.addActionListener(e -> capturarRostro());
    }

    private void buscarEmpleado() {
        try {
            empleadoActual = new EmpleadoDAO().buscarPorCedula(jtxtCedula.getText().trim());
            if (empleadoActual == null || !empleadoActual.isActivo()) {
                jlblEmpleado.setText("Empleado no encontrado.");
                jbtnCapturar.setEnabled(false);
                return;
            }
            jlblEmpleado.setText(empleadoActual.getNombreCompleto());
            jbtnCapturar.setEnabled(true);
            mensaje("Empleado encontrado. Puede capturar el rostro.", Estilos.VERDE_OK);
        } catch (Exception ex) {
            mensaje("Error al buscar empleado: " + ex.getMessage(), Color.RED);
        }
    }

    private void capturarRostro() {
        if (empleadoActual == null) {
            mensaje("Busque un empleado primero.", Color.RED);
            return;
        }

        jbtnCapturar.setEnabled(false);
        jbtnBuscar.setEnabled(false);

        SwingWorker<Void, ImageIcon> worker = new SwingWorker<Void, ImageIcon>() {
            @Override
            protected Void doInBackground() throws Exception {
                cargarOpenCV();

                String rutaClasificador = new File("recursos/clasificadores/haarcascade_frontalface_default.xml")
                        .getAbsolutePath();
                CascadeClassifier clasificador = new CascadeClassifier(rutaClasificador);
                if (clasificador.empty()) {
                    throw new Exception("No se pudo cargar el clasificador Haar Cascade.");
                }

                VideoCapture camara = new VideoCapture(0);
                if (!camara.isOpened()) {
                    throw new Exception("No se pudo abrir la cámara.");
                }

                File carpeta = new File(ReconocimientoFacialUtil.RUTA_ROSTROS, empleadoActual.getCedula());
                carpeta.mkdirs();
                limpiarMuestras(carpeta);

                Mat frame = new Mat();
                Mat gris = new Mat();
                int muestras = 0;
                int intentos = 0;

                while (muestras < 25 && intentos < 450) {
                    intentos++;
                    if (!camara.read(frame) || frame.empty()) continue;

                    Imgproc.cvtColor(frame, gris, Imgproc.COLOR_BGR2GRAY);
                    MatOfRect rostros = new MatOfRect();
                    clasificador.detectMultiScale(gris, rostros, 1.2, 5, 0,
                            new Size(90, 90), new Size());

                    Rect[] detectados = rostros.toArray();
                    if (detectados.length > 0) {
                        Rect r = detectados[0];
                        Imgproc.rectangle(frame, r.tl(), r.br(), new Scalar(0, 180, 0), 2);

                        Mat rostro = new Mat(gris, r);
                        Imgproc.resize(rostro, rostro, new Size(160, 160));
                        File salida = new File(carpeta, "muestra_" + String.format("%02d", muestras + 1) + ".png");
                        Imgcodecs.imwrite(salida.getAbsolutePath(), rostro);
                        muestras++;
                        setProgress(muestras);
                        Thread.sleep(120);
                    }

                    publish(convertirIcono(frame));
                    Thread.sleep(40);
                }

                camara.release();

                if (muestras < 10) {
                    throw new Exception("No se capturaron suficientes muestras. Intente con mejor luz.");
                }

                ReconocimientoFacialUtil.entrenarModelo();
                new RostroDAO().guardarRegistro(
                        empleadoActual.getIdEmpleado(),
                        carpeta.getPath(),
                        ReconocimientoFacialUtil.RUTA_MODELO,
                        muestras);
                return null;
            }

            @Override
            protected void process(java.util.List<ImageIcon> chunks) {
                if (!chunks.isEmpty()) {
                    jlblCamara.setText("");
                    jlblCamara.setIcon(chunks.get(chunks.size() - 1));
                }
            }

            @Override
            protected void done() {
                jbtnBuscar.setEnabled(true);
                jbtnCapturar.setEnabled(empleadoActual != null);
                try {
                    get();
                    mensaje("Rostro registrado y modelo entrenado correctamente.", Estilos.VERDE_OK);
                } catch (Exception ex) {
                    mensaje("Error: " + ex.getCause().getMessage(), Color.RED);
                }
            }
        };

        worker.addPropertyChangeListener(evt -> {
            if ("progress".equals(evt.getPropertyName())) {
                mensaje("Capturando muestras: " + evt.getNewValue() + "/25", Estilos.ROJO_UTA);
            }
        });
        worker.execute();
    }

    private void cargarOpenCV() {
        try {
            System.loadLibrary(Core.NATIVE_LIBRARY_NAME);
        } catch (UnsatisfiedLinkError ignored) {
            // Ya cargado o disponible desde java.library.path.
        }
    }

    private void limpiarMuestras(File carpeta) {
        File[] muestras = carpeta.listFiles((dir, name) -> name.toLowerCase().endsWith(".png"));
        if (muestras == null) return;
        for (File muestra : muestras) {
            muestra.delete();
        }
    }

    private ImageIcon convertirIcono(Mat frame) {
        MatOfByte buffer = new MatOfByte();
        Imgcodecs.imencode(".jpg", frame, buffer);
        return new ImageIcon(buffer.toArray());
    }

    private void mensaje(String texto, Color color) {
        jlblMensaje.setText(texto);
        jlblMensaje.setForeground(color);
    }
}
