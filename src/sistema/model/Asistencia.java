package sistema.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Entidad Asistencia diaria.
 *
 * Jornada Mañana : 08:00 – 13:00
 * Almuerzo        : 13:00 – 14:00  (no se registra, es fijo)
 * Jornada Tarde   : 14:00 – 17:00
 * Total jornada   : 8 horas
 *
 * Atraso se calcula en minutos respecto de las horas de entrada esperadas.
 * Descuento COMPLETO: 0.20 USD × minutos de atraso.
 * Pago PARCIAL      : horas_trabajadas × 5.00 USD (máx 8 h).
 */
public class Asistencia {

    // Horarios estándar
    public static final LocalTime HORA_ENTRADA_MANANA  = LocalTime.of( 8, 0);
    public static final LocalTime HORA_SALIDA_MANANA   = LocalTime.of(13, 0);
    public static final LocalTime HORA_ENTRADA_TARDE   = LocalTime.of(14, 0);
    public static final LocalTime HORA_SALIDA_TARDE    = LocalTime.of(17, 0);

    public static final double SUELDO_COMPLETO         = 1500.00;
    public static final double VALOR_HORA_PARCIAL      =    5.00;
    public static final double DESCUENTO_X_MINUTO      =    0.20;
    public static final double MAX_HORAS_PARCIAL       =    8.00;

    private int        idAsistencia;
    private int        idEmpleado;
    private LocalDate  fecha;
    private LocalTime  entradaManana;
    private LocalTime  salidaManana;
    private LocalTime  entradaTarde;
    private LocalTime  salidaTarde;
    private int        atrasoMinutos;
    private int        salidaAnticipadaMinutos;
    private BigDecimal horasTrabajadas;
    private String     observacion;

    // Datos enriquecidos para reportes (no columnas de BD)
    private String nombreEmpleado;
    private String cedulaEmpleado;
    private String tipoJornada;

    public Asistencia() {}

    // ── Getters / Setters ──────────────────────────────────────
    public int        getIdAsistencia()   { return idAsistencia; }
    public void       setIdAsistencia(int v){ idAsistencia = v; }

    public int        getIdEmpleado()     { return idEmpleado; }
    public void       setIdEmpleado(int v){ idEmpleado = v; }

    public LocalDate  getFecha()          { return fecha; }
    public void       setFecha(LocalDate v){ fecha = v; }

    public LocalTime  getEntradaManana()  { return entradaManana; }
    public void       setEntradaManana(LocalTime v){ entradaManana = v; }

    public LocalTime  getSalidaManana()   { return salidaManana; }
    public void       setSalidaManana(LocalTime v){ salidaManana = v; }

    public LocalTime  getEntradaTarde()   { return entradaTarde; }
    public void       setEntradaTarde(LocalTime v){ entradaTarde = v; }

    public LocalTime  getSalidaTarde()    { return salidaTarde; }
    public void       setSalidaTarde(LocalTime v){ salidaTarde = v; }

    public int        getAtrasoMinutos()  { return atrasoMinutos; }
    public void       setAtrasoMinutos(int v){ atrasoMinutos = v; }

    public int        getSalidaAnticipadaMinutos() { return salidaAnticipadaMinutos; }
    public void       setSalidaAnticipadaMinutos(int v){ salidaAnticipadaMinutos = v; }

    public BigDecimal getHorasTrabajadas(){ return horasTrabajadas; }
    public void       setHorasTrabajadas(BigDecimal v){ horasTrabajadas = v; }

    public String     getObservacion()    { return observacion; }
    public void       setObservacion(String v){ observacion = v; }

    public String     getNombreEmpleado() { return nombreEmpleado; }
    public void       setNombreEmpleado(String v){ nombreEmpleado = v; }

    public String     getCedulaEmpleado() { return cedulaEmpleado; }
    public void       setCedulaEmpleado(String v){ cedulaEmpleado = v; }

    public String     getTipoJornada()    { return tipoJornada; }
    public void       setTipoJornada(String v){ tipoJornada = v; }

    // ── Cálculos auxiliares ────────────────────────────────────

    /** Minutos de atraso en jornada mañana (negativo = adelantado). */
    public int calcularAtrasoManana() {
        if (entradaManana == null) return 0;
        int diff = (int) java.time.Duration.between(HORA_ENTRADA_MANANA, entradaManana).toMinutes();
        return Math.max(0, diff);
    }

    /** Minutos de atraso en jornada tarde. */
    public int calcularAtrasoTarde() {
        if (entradaTarde == null) return 0;
        int diff = (int) java.time.Duration.between(HORA_ENTRADA_TARDE, entradaTarde).toMinutes();
        return Math.max(0, diff);
    }

    /** Descuento total en USD para empleado COMPLETO. */
    public double calcularDescuento() {
        return (atrasoMinutos + salidaAnticipadaMinutos) * DESCUENTO_X_MINUTO;
    }

    /** Sueldo diario neto (solo para reporte; sueldo real es mensual). */
    public double calcularSueldoNeto() {
        return SUELDO_COMPLETO - calcularDescuento();
    }

    /** Pago del día para empleado PARCIAL. */
    public double calcularPagoParcial() {
        if (horasTrabajadas == null) return 0;
        double h = Math.min(horasTrabajadas.doubleValue(), MAX_HORAS_PARCIAL);
        return h * VALOR_HORA_PARCIAL;
    }
}
