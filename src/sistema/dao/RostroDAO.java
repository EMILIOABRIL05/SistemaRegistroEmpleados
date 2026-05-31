package sistema.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;

public class RostroDAO {

    public boolean guardarRegistro(int idEmpleado, String rutaCarpeta,
                                   String rutaModelo, int muestras) throws Exception {
        String sql = "INSERT INTO rostros_empleados " +
                "(estId, rosRutaCarpeta, rosRutaModelo, rosCantidadMuestras, rosActivo) " +
                "VALUES (?,?,?,?,1) " +
                "ON DUPLICATE KEY UPDATE rosRutaCarpeta=VALUES(rosRutaCarpeta), " +
                "rosRutaModelo=VALUES(rosRutaModelo), " +
                "rosCantidadMuestras=VALUES(rosCantidadMuestras), rosActivo=1";

        try (Connection cn = Conexion.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, idEmpleado);
            ps.setString(2, rutaCarpeta);
            ps.setString(3, rutaModelo);
            ps.setInt(4, muestras);
            return ps.executeUpdate() > 0;
        }
    }
}
