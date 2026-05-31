package sistema.view;

import net.sf.jasperreports.engine.*;
import net.sf.jasperreports.engine.data.JRBeanCollectionDataSource;
import net.sf.jasperreports.view.JasperViewer;
import sistema.dao.AsistenciaDAO;
import sistema.dao.EmpleadoDAO;
import sistema.model.Asistencia;
import sistema.model.Empleado;
import sistema.util.Estilos;
import sistema.util.Utilidades;

import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.io.InputStream;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Panel de reporte mensual por empleado.
 * Diferencia entre COMPLETO (descuentos) y PARCIAL (pago por hora).
 */
public class FrmReporteEmpleado extends JPanel {

    private JTextField    txtCedula;
    private JComboBox<String> cboMes, cboAnio;
    private JTable        tabla;
    private DefaultTableModel modelo;
    private JLabel        lblResumen;

    public FrmReporteEmpleado() {
        initComponents();
    }

    private void initComponents() {
        setLayout(new BorderLayout());
        setBackground(Estilos.BLANCO);

        // ── Cabecera ──
        JPanel pnlTop = new JPanel(new BorderLayout());
        pnlTop.setBackground(Estilos.ROJO_UTA);
        pnlTop.setBorder(BorderFactory.createEmptyBorder(10, 16, 10, 16));
        JLabel lbl = new JLabel("Reporte Mensual por Empleado");
        lbl.setFont(Estilos.FUENTE_TITULO);
        lbl.setForeground(Estilos.BLANCO);
        pnlTop.add(lbl, BorderLayout.WEST);

        // ── Filtros ──
        JPanel pnlFiltros = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        pnlFiltros.setBackground(Estilos.GRIS_FONDO);
        pnlFiltros.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Estilos.GRIS_BORDE));

        pnlFiltros.add(etiqueta("Cédula:"));
        txtCedula = new JTextField(14);
        Estilos.estilizarCampo(txtCedula);
        pnlFiltros.add(txtCedula);

        pnlFiltros.add(etiqueta("Mes:"));
        String[] meses = {"Enero","Febrero","Marzo","Abril","Mayo","Junio",
                          "Julio","Agosto","Septiembre","Octubre","Noviembre","Diciembre"};
        cboMes = new JComboBox<>(meses);
        cboMes.setFont(Estilos.FUENTE_NORMAL);
        cboMes.setSelectedIndex(LocalDate.now().getMonthValue() - 1);
        pnlFiltros.add(cboMes);

        pnlFiltros.add(etiqueta("Año:"));
        int anioActual = LocalDate.now().getYear();
        String[] anios = new String[5];
        for (int i = 0; i < 5; i++) anios[i] = String.valueOf(anioActual - i);
        cboAnio = new JComboBox<>(anios);
        cboAnio.setFont(Estilos.FUENTE_NORMAL);
        pnlFiltros.add(cboAnio);

        JButton btnConsultar = new JButton("🔍 Consultar");
        Estilos.estilizarBotonPrimario(btnConsultar);
        pnlFiltros.add(btnConsultar);

        JButton btnJasper = new JButton("📄 Ver PDF");
        Estilos.estilizarBotonSecundario(btnJasper);
        pnlFiltros.add(btnJasper);

        // ── Tabla ──
        String[] cols = {"Fecha","E.Mañana","S.Mañana","E.Tarde","S.Tarde",
                         "Atraso","Salida ant.","Horas","Descuento USD","Sueldo/Pago"};
        modelo = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tabla = new JTable(modelo);
        estilizarTabla(tabla);

        // ── Resumen ──
        lblResumen = new JLabel("  Seleccione cédula, mes y año, luego presione Consultar.", SwingConstants.LEFT);
        lblResumen.setFont(Estilos.FUENTE_NORMAL);
        lblResumen.setForeground(Estilos.ROJO_UTA);
        lblResumen.setBorder(BorderFactory.createEmptyBorder(6, 12, 6, 12));

        add(pnlTop,               BorderLayout.NORTH);
        add(pnlFiltros,           BorderLayout.CENTER);

        JPanel pnlMain = new JPanel(new BorderLayout());
        pnlMain.setBackground(Estilos.BLANCO);
        pnlMain.add(pnlFiltros,          BorderLayout.NORTH);
        pnlMain.add(new JScrollPane(tabla), BorderLayout.CENTER);
        pnlMain.add(lblResumen,          BorderLayout.SOUTH);
        add(pnlTop,   BorderLayout.NORTH);
        add(pnlMain,  BorderLayout.CENTER);

        // Eventos
        btnConsultar.addActionListener(e -> consultar());
        btnJasper.addActionListener(e -> verPDF());
    }

    private void consultar() {
        String cedula = txtCedula.getText().trim();
        if (cedula.isEmpty()) { alerta("Ingrese la cédula."); return; }
        int mes  = cboMes.getSelectedIndex() + 1;
        int anio = Integer.parseInt((String) cboAnio.getSelectedItem());

        try {
            EmpleadoDAO eDao = new EmpleadoDAO();
            Empleado emp = eDao.buscarPorCedula(cedula);
            if (emp == null) { alerta("Empleado no encontrado."); return; }

            List<Asistencia> lista = completarDiasHabiles(
                    new AsistenciaDAO().reporteMensual(emp.getIdEmpleado(), anio, mes), anio, mes);
            modelo.setRowCount(0);

            boolean esCompleto = emp.getTipoJornada() == Empleado.TipoJornada.COMPLETO;
            double totalAtraso = 0, totalDescuento = 0, totalHoras = 0, totalPago = 0;

            for (Asistencia a : lista) {
                int minutosDescuento = a.getAtrasoMinutos() + a.getSalidaAnticipadaMinutos();
                double descuento = minutosDescuento * 0.20;
                double pago      = esCompleto
                        ? (1500.0 / 30.0) - descuento   // pago diario proporcional
                        : (a.getHorasTrabajadas() != null
                            ? a.getHorasTrabajadas().doubleValue() * 5.0 : 0);

                totalAtraso   += a.getAtrasoMinutos();
                totalDescuento += descuento;
                totalHoras    += a.getHorasTrabajadas() != null ? a.getHorasTrabajadas().doubleValue() : 0;
                totalPago     += pago;

                modelo.addRow(new Object[]{
                    a.getFecha().format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy")),
                    Utilidades.formatHora(a.getEntradaManana()),
                    Utilidades.formatHora(a.getSalidaManana()),
                    Utilidades.formatHora(a.getEntradaTarde()),
                    Utilidades.formatHora(a.getSalidaTarde()),
                    a.getAtrasoMinutos(),
                    a.getSalidaAnticipadaMinutos(),
                    a.getHorasTrabajadas() != null ? a.getHorasTrabajadas().toPlainString() : "0.00",
                    String.format("%.2f", descuento),
                    String.format("%.2f", pago)
                });
            }

            String resumen;
            if (esCompleto) {
                double sueldoNeto = 1500.0 - totalDescuento;
                resumen = String.format(
                    "Empleado: %s  |  Tipo: COMPLETO  |  " +
                    "Días trabajados: %d  |  Total atraso: %d min  |  " +
                    "Total descuento: $%.2f  |  Sueldo neto mes: $%.2f",
                    emp.getNombreCompleto(), lista.size(),
                    (int)totalAtraso, totalDescuento, sueldoNeto);
            } else {
                resumen = String.format(
                    "Empleado: %s  |  Tipo: PARCIAL  |  " +
                    "Días trabajados: %d  |  Total horas: %.2f  |  Total a cobrar: $%.2f",
                    emp.getNombreCompleto(), lista.size(), totalHoras, totalPago);
            }
            lblResumen.setText("  " + resumen);

        } catch (Exception ex) {
            alerta("Error: " + ex.getMessage());
            ex.printStackTrace();
        }
    }

    private void verPDF() {
        String cedula = txtCedula.getText().trim();
        if (cedula.isEmpty()) { alerta("Ingrese la cédula primero."); return; }
        int mes  = cboMes.getSelectedIndex() + 1;
        int anio = Integer.parseInt((String) cboAnio.getSelectedItem());

        try {
            EmpleadoDAO eDao = new EmpleadoDAO();
            Empleado emp = eDao.buscarPorCedula(cedula);
            if (emp == null) { alerta("Empleado no encontrado."); return; }

            List<Asistencia> lista = completarDiasHabiles(
                    new AsistenciaDAO().reporteMensual(emp.getIdEmpleado(), anio, mes), anio, mes);
            if (lista.isEmpty()) { alerta("No hay registros para ese período."); return; }

            boolean esCompleto = emp.getTipoJornada() == Empleado.TipoJornada.COMPLETO;

            // Enriquecer lista con tipo para el reporte
            lista.forEach(a -> a.setTipoJornada(emp.getTipoJornada().name()));

            String jrxml = esCompleto
                    ? "/sistema/reports/ReporteCompleto.jasper"
                    : "/sistema/reports/ReporteParcial.jasper";

            InputStream is = getClass().getResourceAsStream(jrxml);
            if (is == null) {
                // Compilar desde .jrxml si no existe .jasper
                String jrxmlPath = jrxml.replace(".jasper", ".jrxml");
                is = getClass().getResourceAsStream(jrxmlPath);
                if (is == null) { alerta("Archivo de reporte no encontrado:\n" + jrxml); return; }
                JasperReport jasperReport = JasperCompileManager.compileReport(is);
                Map<String, Object> params = new HashMap<>();
                params.put("NOMBRE_EMPLEADO", emp.getNombreCompleto());
                params.put("CEDULA",          emp.getCedula());
                params.put("MES_ANIO",        cboMes.getSelectedItem() + " " + anio);
                params.put("TIPO_JORNADA",    emp.getTipoJornada().name());
                JasperPrint print = JasperFillManager.fillReport(jasperReport, params,
                        new JRBeanCollectionDataSource(lista));
                JasperViewer.viewReport(print, false);
            } else {
                Map<String, Object> params = new HashMap<>();
                params.put("NOMBRE_EMPLEADO", emp.getNombreCompleto());
                params.put("CEDULA",          emp.getCedula());
                params.put("MES_ANIO",        cboMes.getSelectedItem() + " " + anio);
                params.put("TIPO_JORNADA",    emp.getTipoJornada().name());
                JasperPrint print = JasperFillManager.fillReport(is, params,
                        new JRBeanCollectionDataSource(lista));
                JasperViewer.viewReport(print, false);
            }
        } catch (Exception ex) {
            alerta("Error al generar PDF: " + ex.getMessage());
            ex.printStackTrace();
        }
    }

    private void estilizarTabla(JTable t) {
        t.setFont(Estilos.FUENTE_NORMAL);
        t.setRowHeight(24);
        t.setSelectionBackground(new Color(255, 220, 220));
        t.setGridColor(Estilos.GRIS_BORDE);
        JTableHeader h = t.getTableHeader();
        h.setBackground(Estilos.ROJO_UTA);
        h.setForeground(Estilos.BLANCO);
        h.setFont(Estilos.FUENTE_SUBTIT);
    }

    private JLabel etiqueta(String t) {
        JLabel l = new JLabel(t);
        l.setFont(Estilos.FUENTE_NORMAL);
        return l;
    }

    private void alerta(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Aviso", JOptionPane.WARNING_MESSAGE);
    }

    private List<Asistencia> completarDiasHabiles(List<Asistencia> registros, int anio, int mes) {
        Map<LocalDate, Asistencia> porFecha = new HashMap<>();
        for (Asistencia a : registros) porFecha.put(a.getFecha(), a);

        List<Asistencia> lista = new java.util.ArrayList<>();
        LocalDate d = LocalDate.of(anio, mes, 1);
        while (d.getMonthValue() == mes) {
            int dia = d.getDayOfWeek().getValue();
            if (dia >= 1 && dia <= 5) {
                Asistencia a = porFecha.get(d);
                if (a == null) {
                    a = new Asistencia();
                    a.setFecha(d);
                    a.setHorasTrabajadas(BigDecimal.ZERO);
                }
                lista.add(a);
            }
            d = d.plusDays(1);
        }
        return lista;
    }
}
