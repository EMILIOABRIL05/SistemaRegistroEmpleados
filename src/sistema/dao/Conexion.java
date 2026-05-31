package sistema.dao;

import java.sql.Connection;
import java.sql.DriverManager;

public class Conexion {

    private Connection c = null;

    public Connection conectar() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            c = DriverManager.getConnection(
                    "jdbc:mysql://127.0.0.1:3307/sistema_empleados?useSSL=false&serverTimezone=America/Guayaquil&allowPublicKeyRetrieval=true",
                    "root",
                    "");
        } catch (Exception ex) {
            ex.printStackTrace();
        }
        return c;
    }

    public static Connection getConexion() {
        return new Conexion().conectar();
    }
}
