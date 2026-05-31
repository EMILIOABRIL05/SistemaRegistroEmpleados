package controlador;

import dao.ConexionDB;
import java.awt.Desktop;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import javax.swing.JOptionPane;

public class ReporteManager {
    public void generarReporteTiempoCompleto(String cedula, int mes, int anio) {
        String sql = "SELECT CONCAT(e.estNombre,' ',e.estApellido) AS empleado, e.estCedula AS cedula, "
                + "a.asiFecha AS fecha, a.asiHoraEntrada AS hora_entrada, a.asiHoraSalida AS hora_salida, "
                + "a.asiMinutosAtraso AS minutos_atraso, a.asiMinutosSalidaAnticipada AS minutos_salida_anticipada, "
                + "a.asiDescuentoTotal AS descuento_total, e.estSueldoBase AS sueldo_base, "
                + "(e.estSueldoBase - IFNULL((SELECT SUM(a2.asiDescuentoTotal) FROM asistencias a2 "
                + "WHERE a2.estId=e.estId AND MONTH(a2.asiFecha)=? AND YEAR(a2.asiFecha)=?),0)) AS sueldo_neto "
                + "FROM empleados e INNER JOIN asistencias a ON e.estId=a.estId "
                + "WHERE e.estCedula=? AND e.estTipo='tiempo_completo' AND MONTH(a.asiFecha)=? AND YEAR(a.asiFecha)=? "
                + "ORDER BY a.asiFecha";
        generarHtml("ReporteTiempoCompleto", sql, cedula, mes, anio, true);
    }

    public void generarReporteTiempoParcial(String cedula, int mes, int anio) {
        String sql = "SELECT CONCAT(e.estNombre,' ',e.estApellido) AS empleado, e.estCedula AS cedula, "
                + "a.asiFecha AS fecha, a.asiHoraEntrada AS hora_entrada, a.asiHoraSalida AS hora_salida, "
                + "a.asiHorasTrabajadas AS horas_trabajadas, e.estTarifaHora AS tarifa_hora, "
                + "((SELECT IFNULL(SUM(a2.asiHorasTrabajadas),0) FROM asistencias a2 WHERE a2.estId=e.estId "
                + "AND MONTH(a2.asiFecha)=? AND YEAR(a2.asiFecha)=?) * e.estTarifaHora "
                + "- (SELECT IFNULL(SUM(a3.asiDescuentoTotal),0) FROM asistencias a3 WHERE a3.estId=e.estId "
                + "AND MONTH(a3.asiFecha)=? AND YEAR(a3.asiFecha)=?)) AS total_a_pagar "
                + "FROM empleados e INNER JOIN asistencias a ON e.estId=a.estId "
                + "WHERE e.estCedula=? AND e.estTipo='tiempo_parcial' AND MONTH(a.asiFecha)=? AND YEAR(a.asiFecha)=? "
                + "ORDER BY a.asiFecha";
        generarHtml("ReporteTiempoParcial", sql, cedula, mes, anio, false);
    }

    private void generarHtml(String nombre, String sql, String cedula, int mes, int anio, boolean completo) {
        File carpeta = new File("reportes/generados");
        if (!carpeta.exists()) carpeta.mkdirs();
        File salida = new File(carpeta, nombre + "_" + cedula + "_" + mes + "_" + anio + ".html");

        try (Connection cn = ConexionDB.conectar();
                PreparedStatement ps = cn.prepareStatement(sql);
                BufferedWriter writer = new BufferedWriter(new FileWriter(salida))) {
            if (completo) {
                ps.setInt(1, mes);
                ps.setInt(2, anio);
                ps.setString(3, cedula);
                ps.setInt(4, mes);
                ps.setInt(5, anio);
            } else {
                ps.setInt(1, mes);
                ps.setInt(2, anio);
                ps.setInt(3, mes);
                ps.setInt(4, anio);
                ps.setString(5, cedula);
                ps.setInt(6, mes);
                ps.setInt(7, anio);
            }

            try (ResultSet rs = ps.executeQuery()) {
                escribirHtml(writer, nombre, rs);
            }

            Desktop.getDesktop().browse(salida.toURI());
        } catch (SQLException | IOException ex) {
            JOptionPane.showMessageDialog(null, "No se pudo generar el reporte: " + ex.getMessage());
        }
    }

    private void escribirHtml(BufferedWriter writer, String titulo, ResultSet rs) throws SQLException, IOException {
        ResultSetMetaData meta = rs.getMetaData();
        int columnas = meta.getColumnCount();
        writer.write("<html><head><meta charset='UTF-8'><title>" + titulo + "</title>");
        writer.write("<style>body{font-family:Arial;margin:24px}table{border-collapse:collapse;width:100%}"
                + "th,td{border:1px solid #999;padding:6px;text-align:left}th{background:#e8eef7}</style>");
        writer.write("</head><body><h2>" + titulo + "</h2><table><tr>");
        for (int i = 1; i <= columnas; i++) writer.write("<th>" + meta.getColumnLabel(i) + "</th>");
        writer.write("</tr>");
        while (rs.next()) {
            writer.write("<tr>");
            for (int i = 1; i <= columnas; i++) writer.write("<td>" + valor(rs.getObject(i)) + "</td>");
            writer.write("</tr>");
        }
        writer.write("</table></body></html>");
    }

    private String valor(Object valor) {
        return valor == null ? "" : valor.toString();
    }
}
