package dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import javax.swing.JOptionPane;

public class ConexionDB {
    private static final String HOST = "localhost";
    private static final String PUERTO = "3307";
    private static final String BASE = "sistema_empleados";
    private static final String USUARIO = "root";
    private static final String CONTRASENA = "";
    private static final String URL = "jdbc:mysql://" + HOST + ":" + PUERTO + "/" + BASE
            + "?useSSL=false&serverTimezone=America/Guayaquil&allowPublicKeyRetrieval=true";

    public static Connection conectar() throws SQLException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            return DriverManager.getConnection(URL, USUARIO, CONTRASENA);
        } catch (ClassNotFoundException ex) {
            JOptionPane.showMessageDialog(null, "No se encontro MySQL Connector/J en las librerias.");
            throw new SQLException("Driver MySQL no encontrado", ex);
        }
    }

    public static void probarConexion() {
        try (Connection cn = conectar()) {
            JOptionPane.showMessageDialog(null, "Conexion exitosa a MySQL.");
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(null, "No se pudo conectar a MySQL: " + ex.getMessage());
        }
    }
}
