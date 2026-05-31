package sistema.dao;

import sistema.model.Empleado;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO para la tabla empleados — CRUD completo.
 */
public class EmpleadoDAO {

    private static final String SELECT_BASE =
        "SELECT estId AS id_empleado, estCedula AS cedula, estNombre AS nombres, " +
        "       estApellido AS apellidos, '' AS correo, estTelefono AS telefono, " +
        "       estDepartamento AS cargo, estTipo AS tipo_jornada, " +
        "       estFechaIngreso AS fecha_ingreso, estActivo AS activo, usuId AS id_usuario " +
        "FROM empleados ";

    // ── Mapeo ResultSet → Empleado ─────────────────────────────
    private Empleado mapear(ResultSet rs) throws SQLException {
        Empleado e = new Empleado();
        e.setIdEmpleado(rs.getInt("id_empleado"));
        e.setCedula(rs.getString("cedula"));
        e.setNombres(rs.getString("nombres"));
        e.setApellidos(rs.getString("apellidos"));
        e.setCorreo(rs.getString("correo"));
        e.setTelefono(rs.getString("telefono"));
        e.setCargo(rs.getString("cargo"));
        e.setTipoJornada(mapearTipoJornada(rs.getString("tipo_jornada")));
        Date fi = rs.getDate("fecha_ingreso");
        e.setFechaIngreso(fi != null ? fi.toLocalDate() : null);
        e.setActivo(rs.getBoolean("activo"));
        int idu = rs.getInt("id_usuario");
        e.setIdUsuario(rs.wasNull() ? null : idu);
        return e;
    }

    // ── CRUD ───────────────────────────────────────────────────

    /** Listar todos los empleados activos. */
    public List<Empleado> listar() throws Exception {
        List<Empleado> lista = new ArrayList<>();
        String sql = SELECT_BASE + "WHERE estActivo = 1 ORDER BY estApellido, estNombre";
        try (Connection cn = Conexion.getConexion();
             Statement st = cn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) lista.add(mapear(rs));
        }
        return lista;
    }

    /** Listar todos (activos e inactivos) — solo ADMIN. */
    public List<Empleado> listarTodos() throws Exception {
        List<Empleado> lista = new ArrayList<>();
        String sql = SELECT_BASE + "ORDER BY estActivo DESC, estApellido, estNombre";
        try (Connection cn = Conexion.getConexion();
             Statement st = cn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) lista.add(mapear(rs));
        }
        return lista;
    }

    /** Buscar por cédula. */
    public Empleado buscarPorCedula(String cedula) throws Exception {
        String sql = SELECT_BASE + "WHERE estCedula = ?";
        try (Connection cn = Conexion.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, cedula);
            ResultSet rs = ps.executeQuery();
            return rs.next() ? mapear(rs) : null;
        }
    }

    /** Buscar por id. */
    public Empleado buscarPorId(int id) throws Exception {
        String sql = SELECT_BASE + "WHERE estId = ?";
        try (Connection cn = Conexion.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            return rs.next() ? mapear(rs) : null;
        }
    }

    public Empleado buscarPorUsuario(int idUsuario) throws Exception {
        String sql = SELECT_BASE + "WHERE usuId = ?";
        try (Connection cn = Conexion.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, idUsuario);
            ResultSet rs = ps.executeQuery();
            return rs.next() ? mapear(rs) : null;
        }
    }

    /** Insertar nuevo empleado; retorna el id generado. */
    public int insertar(Empleado e) throws Exception {
        String sql = "INSERT INTO empleados(estCedula, estNombre, estApellido, estTelefono, " +
                     "estDepartamento, estTipo, estFechaIngreso, estActivo, usuId) " +
                     "VALUES(?,?,?,?,?,?,?,1,?)";
        try (Connection cn = Conexion.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, e.getCedula());
            ps.setString(2, e.getNombres());
            ps.setString(3, e.getApellidos());
            ps.setString(4, e.getTelefono());
            ps.setString(5, e.getCargo());
            ps.setString(6, valorTipoJornada(e.getTipoJornada()));
            ps.setDate(7, e.getFechaIngreso() != null
                    ? Date.valueOf(e.getFechaIngreso()) : Date.valueOf(LocalDate.now()));
            if (e.getIdUsuario() != null)
                ps.setInt(8, e.getIdUsuario());
            else
                ps.setNull(8, Types.INTEGER);
            ps.executeUpdate();
            ResultSet rk = ps.getGeneratedKeys();
            return rk.next() ? rk.getInt(1) : -1;
        }
    }

    /** Actualizar datos de un empleado. */
    public boolean actualizar(Empleado e) throws Exception {
        String sql = "UPDATE empleados SET estCedula=?, estNombre=?, estApellido=?, " +
                     "estTelefono=?, estDepartamento=?, estTipo=?, estFechaIngreso=?, usuId=? " +
                     "WHERE estId=?";
        try (Connection cn = Conexion.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, e.getCedula());
            ps.setString(2, e.getNombres());
            ps.setString(3, e.getApellidos());
            ps.setString(4, e.getTelefono());
            ps.setString(5, e.getCargo());
            ps.setString(6, valorTipoJornada(e.getTipoJornada()));
            ps.setDate(7, e.getFechaIngreso() != null
                    ? Date.valueOf(e.getFechaIngreso()) : null);
            if (e.getIdUsuario() != null)
                ps.setInt(8, e.getIdUsuario());
            else
                ps.setNull(8, Types.INTEGER);
            ps.setInt(9, e.getIdEmpleado());
            return ps.executeUpdate() > 0;
        }
    }

    /** Baja lógica (activo = 0). */
    public boolean eliminar(int idEmpleado) throws Exception {
        String sql = "UPDATE empleados SET estActivo = 0 WHERE estId = ?";
        try (Connection cn = Conexion.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, idEmpleado);
            return ps.executeUpdate() > 0;
        }
    }

    /** Verifica si una cédula ya existe (para validar al insertar). */
    public boolean existeCedula(String cedula) throws Exception {
        String sql = "SELECT COUNT(*) FROM empleados WHERE estCedula = ?";
        try (Connection cn = Conexion.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, cedula);
            ResultSet rs = ps.executeQuery();
            return rs.next() && rs.getInt(1) > 0;
        }
    }

    private Empleado.TipoJornada mapearTipoJornada(String tipo) {
        return "tiempo_completo".equalsIgnoreCase(tipo)
                ? Empleado.TipoJornada.COMPLETO
                : Empleado.TipoJornada.PARCIAL;
    }

    private String valorTipoJornada(Empleado.TipoJornada tipo) {
        return Empleado.TipoJornada.COMPLETO.equals(tipo) ? "tiempo_completo" : "tiempo_parcial";
    }
}
