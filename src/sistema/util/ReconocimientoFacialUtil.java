package sistema.util;

import org.bytedeco.javacpp.Loader;
import org.bytedeco.javacpp.IntPointer;
import org.bytedeco.javacpp.DoublePointer;
import org.bytedeco.javacpp.indexer.IntIndexer;
import org.bytedeco.opencv.global.opencv_core;
import org.bytedeco.opencv.global.opencv_face;
import org.bytedeco.opencv.global.opencv_imgcodecs;
import org.bytedeco.opencv.opencv_core.MatVector;
import org.bytedeco.opencv.opencv_face.LBPHFaceRecognizer;
import sistema.dao.EmpleadoDAO;
import sistema.model.Empleado;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

public final class ReconocimientoFacialUtil {

    public static final String RUTA_ROSTROS = "recursos/rostros";
    public static final String RUTA_MODELO = "recursos/modelos/modelo_lbph.xml";

    private ReconocimientoFacialUtil() {}

    public static final class Resultado {
        private final int idEmpleado;
        private final double confianza;

        public Resultado(int idEmpleado, double confianza) {
            this.idEmpleado = idEmpleado;
            this.confianza = confianza;
        }

        public int getIdEmpleado() {
            return idEmpleado;
        }

        public double getConfianza() {
            return confianza;
        }
    }

    public static void entrenarModelo() throws Exception {
        Loader.load(opencv_face.class);

        File carpetaRostros = new File(RUTA_ROSTROS);
        File[] carpetasEmpleado = carpetaRostros.listFiles(File::isDirectory);
        if (carpetasEmpleado == null || carpetasEmpleado.length == 0) {
            throw new Exception("No existen rostros capturados para entrenar.");
        }

        List<org.bytedeco.opencv.opencv_core.Mat> imagenes = new ArrayList<>();
        List<Integer> etiquetas = new ArrayList<>();
        EmpleadoDAO empleadoDAO = new EmpleadoDAO();

        for (File carpetaEmpleado : carpetasEmpleado) {
            Empleado empleado = empleadoDAO.buscarPorCedula(carpetaEmpleado.getName());
            if (empleado == null) continue;

            File[] muestras = carpetaEmpleado.listFiles((dir, name) -> name.toLowerCase().endsWith(".png"));
            if (muestras == null) continue;

            for (File muestra : muestras) {
                org.bytedeco.opencv.opencv_core.Mat imagen = opencv_imgcodecs.imread(
                        muestra.getAbsolutePath(), opencv_imgcodecs.IMREAD_GRAYSCALE);
                if (imagen != null && !imagen.empty()) {
                    imagenes.add(imagen);
                    etiquetas.add(empleado.getIdEmpleado());
                }
            }
        }

        if (imagenes.isEmpty()) {
            throw new Exception("No hay imágenes válidas para entrenar el modelo.");
        }

        MatVector vectorImagenes = new MatVector(imagenes.size());
        org.bytedeco.opencv.opencv_core.Mat matrizEtiquetas =
                new org.bytedeco.opencv.opencv_core.Mat(etiquetas.size(), 1, opencv_core.CV_32SC1);
        IntIndexer indexer = matrizEtiquetas.createIndexer();

        for (int i = 0; i < imagenes.size(); i++) {
            vectorImagenes.put(i, imagenes.get(i));
            indexer.put(i, 0, etiquetas.get(i));
        }
        indexer.release();

        File modelo = new File(RUTA_MODELO);
        File padre = modelo.getParentFile();
        if (padre != null) padre.mkdirs();

        LBPHFaceRecognizer reconocedor = LBPHFaceRecognizer.create();
        reconocedor.train(vectorImagenes, matrizEtiquetas);
        reconocedor.write(modelo.getAbsolutePath());
    }

    public static Resultado reconocer(String rutaImagen) throws Exception {
        Loader.load(opencv_face.class);

        File modelo = new File(RUTA_MODELO);
        if (!modelo.exists()) {
            throw new Exception("No existe el modelo facial entrenado.");
        }

        org.bytedeco.opencv.opencv_core.Mat rostro = opencv_imgcodecs.imread(
                new File(rutaImagen).getAbsolutePath(), opencv_imgcodecs.IMREAD_GRAYSCALE);
        if (rostro == null || rostro.empty()) {
            throw new Exception("No se pudo leer la imagen del rostro.");
        }

        LBPHFaceRecognizer reconocedor = LBPHFaceRecognizer.create();
        reconocedor.read(modelo.getAbsolutePath());

        IntPointer etiqueta = new IntPointer(1);
        DoublePointer confianza = new DoublePointer(1);
        reconocedor.predict(rostro, etiqueta, confianza);

        return new Resultado(etiqueta.get(0), confianza.get(0));
    }
}
