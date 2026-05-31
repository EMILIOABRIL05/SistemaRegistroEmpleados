package sistema.dao;

import sistema.model.Asistencia;

import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO para la tabla asistencias.
 */
public class AsistenciaDAO {

    // ── Mapeo ResultSet → Asistencia ──────────────────────────
    private Asistencia mapear(ResultSet rs) throws SQLException {
        Asistencia a = new Asistencia();
        a.setIdAsistencia(rs.getInt("id_asistencia"));
        a.setIdEmpleado(rs.getInt("id_empleado"));
        a.setFecha(rs.getDate("fecha").toLocalDate());

        Time em = rs.getTime("entrada_manana");
        a.setEntradaManana(em != null ? em.toLocalTime() : null);
        Time sm = rs.getTime("salida_manana");
        a.setSalidaManana(sm != null ? sm.toLocalTime() : null);
        Time et = rs.getTime("entrada_tarde");
        a.setEntradaTarde(et != null ? et.toLocalTime() : null);
        Time st = rs.getTime("salida_tarde");
        a.setSalidaTarde(st != null ? st.toLocalTime() : null);

        a.setAtrasoMinutos(rs.getInt("atraso_minutos"));
        a.setSalidaAnticipadaMinutos(rs.getInt("salida_anticipada_minutos"));
        a.setHorasTrabajadas(rs.getBigDecimal("horas_trabajadas"));
        a.setObservacion(rs.getString("observacion"));
        return a;
    }

    // ── Consultas ──────────────────────────────────────────────

    /** Verifica si ya existe registro para ese empleado en esa fecha. */
    public boolean existeRegistro(int idEmpleado, LocalDate fecha) throws Exception {
        String sql = "SELECT COUNT(*) FROM asistencias WHERE estId=? AND asiFecha=?";
        try (Connection cn = Conexion.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, idEmpleado);
            ps.setDate(2, Date.valueOf(fecha));
            ResultSet rs = ps.executeQuery();
            return rs.next() && rs.getInt(1) > 0;
        }
    }

    /** Obtiene el registro del día para un empleado (null si no existe). */
    public Asistencia obtenerDelDia(int idEmpleado, LocalDate fecha) throws Exception {
        String sql = SELECT_BASE + "WHERE estId=? AND asiFecha=?";
        try (Connection cn = Conexion.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, idEmpleado);
            ps.setDate(2, Date.valueOf(fecha));
            ResultSet rs = ps.executeQuery();
            return rs.next() ? mapear(rs) : null;
        }
    }

    /** Insertar nuevo registro de asistencia. */
    public boolean insertar(Asistencia a) throws Exception {
        String sql = "INSERT INTO asistencias(estId, asiFecha, asiHoraEntrada, " +
                     "asiHoraSalidaAlmuerzo, asiHoraRegresoAlmuerzo, asiHoraSalida, " +
                     "asiJornada, asiMinutosAtraso, asiMinutosSalidaAnticipada, " +
                     "asiDescuentoTotal, asiHorasTrabajadas) VALUES(?,?,?,?,?,?,?,?,?,?,?)";
        try (Connection cn = Conexion.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, a.getIdEmpleado());
            ps.setDate(2, Date.valueOf(a.getFecha()));
            setTime(ps, 3, a.getEntradaManana() != null ? a.getEntradaManana() : a.getEntradaTarde());
            setTime(ps, 4, a.getSalidaManana());
            setTime(ps, 5, a.getEntradaTarde());
            setTime(ps, 6, a.getSalidaTarde());
            ps.setString(7, "completa");
            ps.setInt(8, a.getAtrasoMinutos());
            ps.setInt(9, a.getSalidaAnticipadaMinutos());
            ps.setBigDecimal(10, BigDecimal.valueOf(a.calcularDescuento()));
            ps.setBigDecimal(11, a.getHorasTrabajadas());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean registrarEntrada(int idEmpleado, LocalDate fecha, LocalTime horaEntrada,
                                    int atrasoMinutos) throws Exception {
        String sql = "INSERT INTO asistencias(estId, asiFecha, asiHoraEntrada, " +
                     "asiHoraSalidaAlmuerzo, asiHoraRegresoAlmuerzo, asiHoraSalida, " +
                     "asiJornada, asiMinutosAtraso, asiMinutosSalidaAnticipada, " +
                     "asiDescuentoTotal, asiHorasTrabajadas) VALUES(?,?,?,?,?,?,?,?,?,?,?)";
        try (Connection cn = Conexion.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, idEmpleado);
            ps.setDate(2, Date.valueOf(fecha));
            ps.setTime(3, Time.valueOf(horaEntrada));
            ps.setNull(4, Types.TIME);
            ps.setNull(5, Types.TIME);
            ps.setNull(6, Types.TIME);
            ps.setString(7, "completa");
            ps.setInt(8, atrasoMinutos);
            ps.setInt(9, 0);
            ps.setBigDecimal(10, BigDecimal.valueOf(atrasoMinutos * 0.20));
            ps.setBigDecimal(11, BigDecimal.ZERO);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean registrarSalidaAlmuerzo(int idAsistencia, LocalTime hora) throws Exception {
        String sql = "UPDATE asistencias SET asiHoraSalidaAlmuerzo=? WHERE asiId=?";
        try (Connection cn = Conexion.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setTime(1, Time.valueOf(hora));
            ps.setInt(2, idAsistencia);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean registrarRegresoAlmuerzo(Asistencia a, LocalTime horaRegreso,
                                            int atrasoMinutos) throws Exception {
        a.setEntradaTarde(horaRegreso);
        a.setAtrasoMinutos(atrasoMinutos);

        String sql = "UPDATE asistencias SET asiHoraRegresoAlmuerzo=?, " +
                     "asiMinutosAtraso=?, asiDescuentoTotal=? WHERE asiId=?";
        try (Connection cn = Conexion.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setTime(1, Time.valueOf(horaRegreso));
            ps.setInt(2, atrasoMinutos);
            ps.setBigDecimal(3, BigDecimal.valueOf(a.calcularDescuento()));
            ps.setInt(4, a.getIdAsistencia());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean registrarSalidaFinal(Asistencia a, LocalTime horaSalida, BigDecimal horas,
                                        int atrasoMinutos, int salidaAnticipadaMinutos) throws Exception {
        a.setSalidaTarde(horaSalida);
        a.setHorasTrabajadas(horas);
        a.setAtrasoMinutos(atrasoMinutos);
        a.setSalidaAnticipadaMinutos(salidaAnticipadaMinutos);

        String sql = "UPDATE asistencias SET asiHoraSalida=?, asiMinutosAtraso=?, " +
                     "asiMinutosSalidaAnticipada=?, asiDescuentoTotal=?, " +
                     "asiHorasTrabajadas=? WHERE asiId=?";
        try (Connection cn = Conexion.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setTime(1, Time.valueOf(horaSalida));
            ps.setInt(2, atrasoMinutos);
            ps.setInt(3, salidaAnticipadaMinutos);
            ps.setBigDecimal(4, BigDecimal.valueOf(a.calcularDescuento()));
            ps.setBigDecimal(5, horas);
            ps.setInt(6, a.getIdAsistencia());
            return ps.executeUpdate() > 0;
        }
    }

    /** Actualizar registro existente (para completar jornada tarde si solo se registró mañana). */
    public boolean actualizar(Asistencia a) throws Exception {
        String sql = "UPDATE asistencias SET asiHoraEntrada=?, asiHoraSalida=?, " +
                     "asiMinutosAtraso=?, asiMinutosSalidaAnticipada=?, " +
                     "asiDescuentoTotal=?, asiHorasTrabajadas=? " +
                     "WHERE asiId=?";
        try (Connection cn = Conexion.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            setTime(ps, 1, a.getEntradaManana() != null ? a.getEntradaManana() : a.getEntradaTarde());
            setTime(ps, 2, a.getSalidaTarde() != null ? a.getSalidaTarde() : a.getSalidaManana());
            ps.setInt(3, a.getAtrasoMinutos());
            ps.setInt(4, a.getSalidaAnticipadaMinutos());
            ps.setBigDecimal(5, BigDecimal.valueOf(a.calcularDescuento()));
            ps.setBigDecimal(6, a.getHorasTrabajadas());
            ps.setInt(7, a.getIdAsistencia());
            return ps.executeUpdate() > 0;
        }
    }

    public Asistencia buscarPorCedulaYFecha(String cedula, LocalDate fecha) throws Exception {
        String sql = SELECT_REPORTE + "WHERE e.estCedula = ? AND a.asiFecha = ?";
        try (Connection cn = Conexion.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, cedula);
            ps.setDate(2, Date.valueOf(fecha));
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                Asistencia a = mapear(rs);
                a.setCedulaEmpleado(rs.getString("cedula"));
                a.setNombreEmpleado(rs.getString("nombre_emp"));
                a.setTipoJornada(rs.getString("tipo_jornada"));
                return a;
            }
            return null;
        }
    }

    /** Reporte mensual de un empleado (todos los registros del mes). */
    public List<Asistencia> reporteMensual(int idEmpleado, int anio, int mes) throws Exception {
        String sql = SELECT_REPORTE +
                     "WHERE a.estId = ? AND YEAR(a.asiFecha)=? AND MONTH(a.asiFecha)=? " +
                     "ORDER BY a.asiFecha";
        List<Asistencia> lista = new ArrayList<>();
        try (Connection cn = Conexion.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, idEmpleado);
            ps.setInt(2, anio);
            ps.setInt(3, mes);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Asistencia a = mapear(rs);
                a.setCedulaEmpleado(rs.getString("cedula"));
                a.setNombreEmpleado(rs.getString("nombre_emp"));
                a.setTipoJornada(rs.getString("tipo_jornada"));
                lista.add(a);
            }
        }
        return lista;
    }

    /** Asistencias por fecha (todos los empleados) — para reporte de fecha. */
    public List<Asistencia> porFecha(LocalDate fecha) throws Exception {
        String sql = SELECT_REPORTE +
                     "WHERE a.asiFecha = ? " +
                     "ORDER BY e.estApellido, e.estNombre";
        List<Asistencia> lista = new ArrayList<>();
        try (Connection cn = Conexion.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(fecha));
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Asistencia a = mapear(rs);
                a.setCedulaEmpleado(rs.getString("cedula"));
                a.setNombreEmpleado(rs.getString("nombre_emp"));
                a.setTipoJornada(rs.getString("tipo_jornada"));
                lista.add(a);
            }
        }
        return lista;
    }

    // ── Helper ─────────────────────────────────────────────────
    private void setTime(PreparedStatement ps, int idx, LocalTime t) throws SQLException {
        if (t != null) ps.setTime(idx, Time.valueOf(t));
        else           ps.setNull(idx, Types.TIME);
    }

    private static final String SELECT_BASE =
        "SELECT asiId AS id_asistencia, estId AS id_empleado, asiFecha AS fecha, " +
        "       asiHoraEntrada AS entrada_manana, asiHoraSalidaAlmuerzo AS salida_manana, " +
        "       asiHoraRegresoAlmuerzo AS entrada_tarde, asiHoraSalida AS salida_tarde, " +
        "       asiMinutosAtraso AS atraso_minutos, " +
        "       asiMinutosSalidaAnticipada AS salida_anticipada_minutos, " +
        "       asiHorasTrabajadas AS horas_trabajadas, " +
        "       asiJornada AS observacion " +
        "FROM asistencias ";

    private static final String SELECT_REPORTE =
        "SELECT a.asiId AS id_asistencia, a.estId AS id_empleado, a.asiFecha AS fecha, " +
        "       a.asiHoraEntrada AS entrada_manana, a.asiHoraSalidaAlmuerzo AS salida_manana, " +
        "       a.asiHoraRegresoAlmuerzo AS entrada_tarde, a.asiHoraSalida AS salida_tarde, " +
        "       a.asiMinutosAtraso AS atraso_minutos, " +
        "       a.asiMinutosSalidaAnticipada AS salida_anticipada_minutos, " +
        "       a.asiHorasTrabajadas AS horas_trabajadas, " +
        "       a.asiJornada AS observacion, e.estCedula AS cedula, " +
        "       CONCAT(e.estNombre,' ',e.estApellido) AS nombre_emp, e.estTipo AS tipo_jornada " +
        "FROM asistencias a JOIN empleados e ON e.estId = a.estId ";
}
