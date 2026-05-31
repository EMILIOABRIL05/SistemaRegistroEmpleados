package sistema.dao;

import sistema.model.Usuario;
import sistema.util.Utilidades;

import java.sql.*;

/**
 * DAO para la tabla usuarios.
 */
public class UsuarioDAO {

    /** Autentica usuario: retorna el objeto Usuario o null si falla. */
    public Usuario autenticar(String username, String password) throws Exception {
        String sql = "SELECT usuId, usuCedula, usuContrasena, usuRol, usuActivo " +
                     "FROM usuarios WHERE usuCedula = ? AND usuActivo = 1";
        try (Connection cn = Conexion.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, username);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                String passwordBD = rs.getString("usuContrasena");
                if (passwordBD.equals(password) || passwordBD.equalsIgnoreCase(Utilidades.sha256(password))) {
                    Usuario u = new Usuario();
                    u.setIdUsuario(rs.getInt("usuId"));
                    u.setUsername(rs.getString("usuCedula"));
                    u.setPasswordHash(passwordBD);
                    u.setPerfil(mapearPerfil(rs.getString("usuRol")));
                    u.setActivo(rs.getBoolean("usuActivo"));
                    return u;
                }
            }
        }
        return null;
    }

    /** Inserta un nuevo usuario; retorna el id generado. */
    public int insertar(Usuario u) throws Exception {
        String sql = "INSERT INTO usuarios(usuCedula, usuContrasena, usuRol, usuActivo) VALUES(?,?,?,1)";
        try (Connection cn = Conexion.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, u.getUsername());
            ps.setString(2, u.getPasswordHash());
            ps.setString(3, u.isAdmin() ? "administrador" : "empleado");
            ps.executeUpdate();
            ResultSet rs = ps.getGeneratedKeys();
            return rs.next() ? rs.getInt(1) : -1;
        }
    }

    /** Verifica si existe un username. */
    public boolean existeUsername(String username) throws Exception {
        String sql = "SELECT COUNT(*) FROM usuarios WHERE usuCedula = ?";
        try (Connection cn = Conexion.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, username);
            ResultSet rs = ps.executeQuery();
            return rs.next() && rs.getInt(1) > 0;
        }
    }

    /** Cambia la contraseña de un usuario. */
    public boolean cambiarPassword(int idUsuario, String nuevaPassword) throws Exception {
        String sql = "UPDATE usuarios SET usuContrasena = ? WHERE usuId = ?";
        try (Connection cn = Conexion.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, Utilidades.sha256(nuevaPassword));
            ps.setInt(2, idUsuario);
            return ps.executeUpdate() > 0;
        }
    }

    private Usuario.Perfil mapearPerfil(String rol) {
        return "administrador".equalsIgnoreCase(rol)
                ? Usuario.Perfil.ADMIN
                : Usuario.Perfil.EMPLEADO;
    }
}
