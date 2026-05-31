package sistema.view;

import net.sf.jasperreports.engine.*;
import net.sf.jasperreports.engine.data.JRBeanCollectionDataSource;
import net.sf.jasperreports.view.JasperViewer;
import sistema.dao.AsistenciaDAO;
import sistema.model.Asistencia;
import sistema.util.Estilos;
import sistema.util.Utilidades;

import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.io.InputStream;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Panel de consulta de asistencias por fecha.
 * Muestra todos los empleados que registraron ese día con horas de entrada/salida.
 */
public class FrmReporteFecha extends JPanel {

    private JTextField      txtFecha;
    private JTable          tabla;
    private DefaultTableModel modelo;
    private JLabel          lblTotal;

    public FrmReporteFecha() {
        initComponents();
    }

    private void initComponents() {
        setLayout(new BorderLayout());
        setBackground(Estilos.BLANCO);

        // ── Cabecera ──
        JPanel pnlTop = new JPanel(new BorderLayout());
        pnlTop.setBackground(Estilos.ROJO_UTA);
        pnlTop.setBorder(BorderFactory.createEmptyBorder(10, 16, 10, 16));
        JLabel lbl = new JLabel("Reporte de Asistencias por Fecha");
        lbl.setFont(Estilos.FUENTE_TITULO);
        lbl.setForeground(Estilos.BLANCO);
        pnlTop.add(lbl, BorderLayout.WEST);

        // ── Filtros ──
        JPanel pnlFiltros = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        pnlFiltros.setBackground(Estilos.GRIS_FONDO);
        pnlFiltros.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Estilos.GRIS_BORDE));

        pnlFiltros.add(etiqueta("Fecha (AAAA-MM-DD):"));
        txtFecha = new JTextField(LocalDate.now().toString(), 12);
        Estilos.estilizarCampo(txtFecha);
        pnlFiltros.add(txtFecha);

        JButton btnConsultar = new JButton("🔍 Consultar");
        Estilos.estilizarBotonPrimario(btnConsultar);
        pnlFiltros.add(btnConsultar);

        JButton btnHoy = new JButton("📅 Hoy");
        Estilos.estilizarBotonSecundario(btnHoy);
        pnlFiltros.add(btnHoy);

        JButton btnJasper = new JButton("📄 Ver PDF");
        Estilos.estilizarBotonSecundario(btnJasper);
        pnlFiltros.add(btnJasper);

        // ── Tabla ──
        String[] cols = {"Cédula","Nombre Completo","Tipo Jornada",
                          "E.Mañana","S.Mañana","E.Tarde","S.Tarde",
                          "Horas","Atraso","Salida ant."};
        modelo = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tabla = new JTable(modelo);
        tabla.setFont(Estilos.FUENTE_NORMAL);
        tabla.setRowHeight(24);
        tabla.setSelectionBackground(new Color(255, 220, 220));
        tabla.setGridColor(Estilos.GRIS_BORDE);
        JTableHeader h = tabla.getTableHeader();
        h.setBackground(Estilos.ROJO_UTA);
        h.setForeground(Estilos.BLANCO);
        h.setFont(Estilos.FUENTE_SUBTIT);

        // ── Total ──
        lblTotal = new JLabel("  Seleccione una fecha y presione Consultar.", SwingConstants.LEFT);
        lblTotal.setFont(Estilos.FUENTE_NORMAL);
        lblTotal.setForeground(Estilos.ROJO_UTA);
        lblTotal.setBorder(BorderFactory.createEmptyBorder(6, 12, 6, 12));

        JPanel pnlMain = new JPanel(new BorderLayout());
        pnlMain.add(pnlFiltros,              BorderLayout.NORTH);
        pnlMain.add(new JScrollPane(tabla),  BorderLayout.CENTER);
        pnlMain.add(lblTotal,                BorderLayout.SOUTH);

        add(pnlTop,  BorderLayout.NORTH);
        add(pnlMain, BorderLayout.CENTER);

        // Eventos
        btnConsultar.addActionListener(e -> consultar());
        btnHoy.addActionListener(e -> {
            txtFecha.setText(LocalDate.now().toString());
            consultar();
        });
        btnJasper.addActionListener(e -> verPDF());
        txtFecha.addActionListener(e -> consultar());
    }

    private void consultar() {
        LocalDate fecha;
        try {
            fecha = LocalDate.parse(txtFecha.getText().trim());
        } catch (Exception ex) {
            alerta("Fecha inválida. Use formato AAAA-MM-DD."); return;
        }

        try {
            List<Asistencia> lista = new AsistenciaDAO().porFecha(fecha);
            modelo.setRowCount(0);
            int totalEmpleados = lista.size();
            int totalAtraso    = 0;

            for (Asistencia a : lista) {
                totalAtraso += a.getAtrasoMinutos();
                modelo.addRow(new Object[]{
                    a.getCedulaEmpleado(),
                    a.getNombreEmpleado(),
                    a.getTipoJornada(),
                    Utilidades.formatHora(a.getEntradaManana()),
                    Utilidades.formatHora(a.getSalidaManana()),
                    Utilidades.formatHora(a.getEntradaTarde()),
                    Utilidades.formatHora(a.getSalidaTarde()),
                    a.getHorasTrabajadas() != null ? a.getHorasTrabajadas().toPlainString() : "0.00",
                    a.getAtrasoMinutos(),
                    a.getSalidaAnticipadaMinutos()
                });
            }

            lblTotal.setText(String.format("  Fecha: %s  |  Empleados presentes: %d  |  " +
                    "Total atraso acumulado: %d min",
                    fecha.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")),
                    totalEmpleados, totalAtraso));

            if (lista.isEmpty()) {
                lblTotal.setText("  No hay registros para la fecha: " +
                        fecha.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));
            }
        } catch (Exception ex) {
            alerta("Error: " + ex.getMessage());
            ex.printStackTrace();
        }
    }

    private void verPDF() {
        LocalDate fecha;
        try { fecha = LocalDate.parse(txtFecha.getText().trim()); }
        catch (Exception ex) { alerta("Fecha inválida."); return; }

        try {
            List<Asistencia> lista = new AsistenciaDAO().porFecha(fecha);
            if (lista.isEmpty()) { alerta("No hay registros para esa fecha."); return; }

            InputStream is = getClass().getResourceAsStream("/sistema/reports/ReporteFecha.jasper");
            if (is == null) {
                String jrxmlPath = "/sistema/reports/ReporteFecha.jrxml";
                is = getClass().getResourceAsStream(jrxmlPath);
                if (is == null) { alerta("Archivo de reporte no encontrado."); return; }
                JasperReport jr = JasperCompileManager.compileReport(is);
                Map<String, Object> p = new HashMap<>();
                p.put("FECHA_REPORTE", fecha.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));
                JasperPrint print = JasperFillManager.fillReport(jr, p,
                        new JRBeanCollectionDataSource(lista));
                JasperViewer.viewReport(print, false);
            } else {
                Map<String, Object> p = new HashMap<>();
                p.put("FECHA_REPORTE", fecha.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));
                JasperPrint print = JasperFillManager.fillReport(is, p,
                        new JRBeanCollectionDataSource(lista));
                JasperViewer.viewReport(print, false);
            }
        } catch (Exception ex) {
            alerta("Error al generar PDF: " + ex.getMessage());
            ex.printStackTrace();
        }
    }

    private JLabel etiqueta(String t) {
        JLabel l = new JLabel(t);
        l.setFont(Estilos.FUENTE_NORMAL);
        return l;
    }

    private void alerta(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Aviso", JOptionPane.WARNING_MESSAGE);
    }
}
