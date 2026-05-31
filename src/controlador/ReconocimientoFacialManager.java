package controlador;

import dao.EmpleadoDAO;
import dao.RostroDAO;
import dao.UsuarioDAO;
import java.awt.Desktop;
import java.awt.Image;
import java.awt.image.BufferedImage;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.HashMap;
import java.util.Map;
import javax.imageio.ImageIO;
import javax.swing.ImageIcon;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.filechooser.FileNameExtensionFilter;
import modelo.Empleado;
import modelo.RostroEmpleado;
import modelo.Usuario;

public class ReconocimientoFacialManager {
    public static final double UMBRAL_CONFIANZA = 30.0;
    public static final String RUTA_ROSTROS = "recursos/rostros";
    public static final String RUTA_MODELO = "recursos/modelos/modelo_hash.txt";

    private Empleado empleadoReconocido;
    private double ultimaConfianza = 100.0;
    private final EmpleadoDAO empleadoDAO = new EmpleadoDAO();
    private final UsuarioDAO usuarioDAO = new UsuarioDAO();
    private final RostroDAO rostroDAO = new RostroDAO();

    public boolean inicializarOpenCV() {
        return true;
    }

    public boolean verificarDependencias() {
        return true;
    }

    public boolean iniciarCamara() {
        JOptionPane.showMessageDialog(null,
                "Modo sin OpenCV: seleccione imagenes del rostro desde archivos JPG/PNG.");
        return true;
    }

    public void detenerCamara() {
    }

    public int capturarMuestras(String cedula, JLabel lblCamara, int cantidad) {
        Empleado empleado = empleadoDAO.buscarPorCedula(cedula);
        if (empleado == null) {
            JOptionPane.showMessageDialog(null, "Empleado no encontrado.");
            return 0;
        }

        JFileChooser chooser = crearSelectorImagenes(true);
        chooser.setDialogTitle("Seleccione varias fotos del rostro del empleado");
        if (chooser.showOpenDialog(null) != JFileChooser.APPROVE_OPTION) return 0;

        File carpeta = new File(RUTA_ROSTROS, cedula);
        if (!carpeta.exists()) carpeta.mkdirs();

        int copiadas = 0;
        File[] archivos = chooser.getSelectedFiles();
        for (File origen : archivos) {
            if (copiadas >= cantidad) break;
            copiadas++;
            File destino = new File(carpeta, "rostro_" + copiadas + extension(origen.getName()));
            try {
                Files.copy(origen.toPath(), destino.toPath(), StandardCopyOption.REPLACE_EXISTING);
                mostrarImagen(destino, lblCamara);
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(null, "No se pudo copiar imagen: " + ex.getMessage());
            }
        }

        rostroDAO.registrarRostro(empleado.getEstId(), carpeta.getPath(), RUTA_MODELO, copiadas);
        return copiadas;
    }

    public boolean entrenarModelo() {
        File carpetaModelo = new File("recursos/modelos");
        if (!carpetaModelo.exists()) carpetaModelo.mkdirs();

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(RUTA_MODELO))) {
            int registros = 0;
            for (RostroEmpleado rostro : rostroDAO.obtenerRostrosActivos()) {
                File carpeta = new File(rostro.getRosRutaCarpeta());
                File[] imagenes = listarImagenes(carpeta);
                if (imagenes == null) continue;
                for (File imagen : imagenes) {
                    String hash = calcularHashImagen(imagen);
                    if (hash != null) {
                        writer.write(rostro.getEstId() + ";" + hash);
                        writer.newLine();
                        registros++;
                    }
                }
            }
            if (registros == 0) {
                JOptionPane.showMessageDialog(null, "No hay muestras para entrenar.");
                return false;
            }
            return true;
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(null, "No se pudo entrenar el modelo: " + ex.getMessage());
            return false;
        }
    }

    public boolean cargarModelo() {
        return existeModeloEntrenado();
    }

    public boolean existeModeloEntrenado() {
        return new File(RUTA_MODELO).exists();
    }

    public Empleado reconocerRostroDesdeCamara() {
        empleadoReconocido = null;
        ultimaConfianza = 100.0;
        if (!existeModeloEntrenado()) {
            JOptionPane.showMessageDialog(null, "Primero registre rostros y entrene el modelo.");
            return null;
        }

        JFileChooser chooser = crearSelectorImagenes(false);
        chooser.setDialogTitle("Seleccione una imagen para login facial simulado");
        if (chooser.showOpenDialog(null) != JFileChooser.APPROVE_OPTION) return null;

        String hashConsulta = calcularHashImagen(chooser.getSelectedFile());
        if (hashConsulta == null) return null;

        ResultadoReconocimiento resultado = buscarCoincidencia(hashConsulta);
        if (resultado != null && validarConfianza(resultado.confianza)) {
            ultimaConfianza = resultado.confianza;
            empleadoReconocido = empleadoDAO.buscarPorId(resultado.estId);
            return empleadoReconocido;
        }

        if (resultado != null) ultimaConfianza = resultado.confianza;
        return null;
    }

    public Usuario autenticarPorRostro() {
        Empleado empleado = reconocerRostroDesdeCamara();
        if (empleado == null) return null;
        Usuario usuario = usuarioDAO.buscarUsuarioPorEmpleadoId(empleado.getEstId());
        if (usuario != null && usuario.isUsuActivo()) {
            Sesion.guardarUsuario(usuario);
            return usuario;
        }
        return null;
    }

    public Empleado obtenerEmpleadoReconocido() {
        return empleadoReconocido;
    }

    public double getUltimaConfianza() {
        return ultimaConfianza;
    }

    public boolean validarConfianza(double confianza) {
        return confianza <= UMBRAL_CONFIANZA;
    }

    public void abrirCarpetaRostros() {
        try {
            File carpeta = new File(RUTA_ROSTROS);
            if (!carpeta.exists()) carpeta.mkdirs();
            Desktop.getDesktop().open(carpeta);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(null, "No se pudo abrir la carpeta: " + ex.getMessage());
        }
    }

    private JFileChooser crearSelectorImagenes(boolean multiple) {
        JFileChooser chooser = new JFileChooser();
        chooser.setMultiSelectionEnabled(multiple);
        chooser.setFileFilter(new FileNameExtensionFilter("Imagenes JPG y PNG", "jpg", "jpeg", "png"));
        return chooser;
    }

    private File[] listarImagenes(File carpeta) {
        if (carpeta == null || !carpeta.exists()) return null;
        return carpeta.listFiles((dir, name) -> {
            String n = name.toLowerCase();
            return n.endsWith(".jpg") || n.endsWith(".jpeg") || n.endsWith(".png");
        });
    }

    private String extension(String nombre) {
        int punto = nombre.lastIndexOf('.');
        return punto >= 0 ? nombre.substring(punto).toLowerCase() : ".png";
    }

    private void mostrarImagen(File archivo, JLabel label) {
        try {
            BufferedImage img = ImageIO.read(archivo);
            if (img == null) return;
            Image escalada = img.getScaledInstance(360, 260, Image.SCALE_SMOOTH);
            label.setIcon(new ImageIcon(escalada));
            label.setText("");
        } catch (IOException ex) {
            label.setText("Imagen registrada");
        }
    }

    private String calcularHashImagen(File archivo) {
        try {
            BufferedImage original = ImageIO.read(archivo);
            if (original == null) return null;
            BufferedImage pequena = new BufferedImage(8, 8, BufferedImage.TYPE_BYTE_GRAY);
            pequena.getGraphics().drawImage(original, 0, 0, 8, 8, null);

            int[] valores = new int[64];
            int suma = 0;
            int i = 0;
            for (int y = 0; y < 8; y++) {
                for (int x = 0; x < 8; x++) {
                    int gris = pequena.getRaster().getSample(x, y, 0);
                    valores[i++] = gris;
                    suma += gris;
                }
            }

            int promedio = suma / 64;
            StringBuilder hash = new StringBuilder();
            for (int valor : valores) hash.append(valor >= promedio ? '1' : '0');
            return hash.toString();
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(null, "No se pudo leer imagen: " + ex.getMessage());
            return null;
        }
    }

    private ResultadoReconocimiento buscarCoincidencia(String hashConsulta) {
        Map<Integer, Double> mejores = new HashMap<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(RUTA_MODELO))) {
            String linea;
            while ((linea = reader.readLine()) != null) {
                String[] partes = linea.split(";");
                if (partes.length != 2) continue;
                int estId = Integer.parseInt(partes[0]);
                double confianza = distanciaPorcentual(hashConsulta, partes[1]);
                if (!mejores.containsKey(estId) || confianza < mejores.get(estId)) {
                    mejores.put(estId, confianza);
                }
            }
        } catch (IOException | NumberFormatException ex) {
            JOptionPane.showMessageDialog(null, "No se pudo leer el modelo: " + ex.getMessage());
            return null;
        }

        ResultadoReconocimiento mejor = null;
        for (Map.Entry<Integer, Double> item : mejores.entrySet()) {
            if (mejor == null || item.getValue() < mejor.confianza) {
                mejor = new ResultadoReconocimiento(item.getKey(), item.getValue());
            }
        }
        return mejor;
    }

    private double distanciaPorcentual(String a, String b) {
        int distancia = 0;
        int limite = Math.min(a.length(), b.length());
        for (int i = 0; i < limite; i++) {
            if (a.charAt(i) != b.charAt(i)) distancia++;
        }
        return (distancia * 100.0) / 64.0;
    }

    private static class ResultadoReconocimiento {
        private final int estId;
        private final double confianza;

        private ResultadoReconocimiento(int estId, double confianza) {
            this.estId = estId;
            this.confianza = confianza;
        }
    }
}
