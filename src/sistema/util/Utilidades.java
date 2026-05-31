package sistema.util;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.security.MessageDigest;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

/**
 * Métodos utilitarios del sistema.
 */
public final class Utilidades {

    public static final DateTimeFormatter FMT_HORA  = DateTimeFormatter.ofPattern("HH:mm");
    public static final DateTimeFormatter FMT_FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private Utilidades() {}

    /** Genera hash SHA-256 en hexadecimal (minúsculas). */
    public static String sha256(String texto) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] bytes = md.digest(texto.getBytes("UTF-8"));
            StringBuilder sb = new StringBuilder();
            for (byte b : bytes) sb.append(String.format("%02x", b));
            return sb.toString();
        } catch (Exception e) {
            throw new RuntimeException("Error al calcular SHA-256", e);
        }
    }

    /** Formatea una hora: "08:00" o "--" si es null. */
    public static String formatHora(LocalTime t) {
        return t != null ? t.format(FMT_HORA) : "--:--";
    }

    /** Convierte string "HH:mm" a LocalTime; null si vacío/inválido. */
    public static LocalTime parseHora(String s) {
        if (s == null || s.trim().isEmpty()) return null;
        try { return LocalTime.parse(s.trim(), FMT_HORA); }
        catch (Exception e) { return null; }
    }

    /**
     * Calcula horas trabajadas en decimal a partir de las 4 horas de jornada.
     * Descuenta automáticamente el almuerzo (13:00–14:00).
     */
    public static BigDecimal calcularHoras(LocalTime em, LocalTime sm,
                                           LocalTime et, LocalTime st) {
        double minutos = 0;
        if (em != null && sm != null) {
            minutos += java.time.Duration.between(em, sm).toMinutes();
        }
        if (et != null && st != null) {
            minutos += java.time.Duration.between(et, st).toMinutes();
        }
        double horas = minutos / 60.0;
        return BigDecimal.valueOf(horas).setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * Calcula minutos de atraso sumando mañana y tarde.
     * Atraso mañana: entrada real > 08:00
     * Atraso tarde : entrada real > 14:00
     */
    public static int calcularAtraso(LocalTime em, LocalTime et) {
        int atraso = 0;
        if (em != null) {
            long diff = java.time.Duration.between(
                    LocalTime.of(8, 0), em).toMinutes();
            if (diff > 0) atraso += diff;
        }
        if (et != null) {
            long diff = java.time.Duration.between(
                    LocalTime.of(14, 0), et).toMinutes();
            if (diff > 0) atraso += diff;
        }
        return atraso;
    }

    public static int calcularSalidaAnticipada(LocalTime sm, LocalTime st) {
        int minutos = 0;
        if (sm != null && sm.isBefore(LocalTime.of(13, 0))) {
            minutos += java.time.Duration.between(sm, LocalTime.of(13, 0)).toMinutes();
        }
        if (st != null && st.isBefore(LocalTime.of(17, 0))) {
            minutos += java.time.Duration.between(st, LocalTime.of(17, 0)).toMinutes();
        }
        return minutos;
    }

    public static BigDecimal calcularHorasEmpresa(LocalTime entrada, LocalTime salida) {
        if (entrada == null || salida == null || !salida.isAfter(entrada)) {
            return BigDecimal.ZERO;
        }

        long minutos = java.time.Duration.between(entrada, salida).toMinutes();
        if (entrada.isBefore(LocalTime.of(13, 0)) && salida.isAfter(LocalTime.of(14, 0))) {
            minutos -= 60;
        }

        double horas = Math.min(minutos / 60.0, 8.0);
        return BigDecimal.valueOf(horas).setScale(2, RoundingMode.HALF_UP);
    }

    public static BigDecimal calcularHorasEmpresa(LocalTime entrada, LocalTime salidaAlmuerzo,
                                                  LocalTime regresoAlmuerzo, LocalTime salidaFinal) {
        if (entrada == null || salidaFinal == null || !salidaFinal.isAfter(entrada)) {
            return BigDecimal.ZERO;
        }

        long minutos;
        if (salidaAlmuerzo != null && regresoAlmuerzo != null
                && salidaAlmuerzo.isAfter(entrada)
                && salidaFinal.isAfter(regresoAlmuerzo)) {
            minutos = java.time.Duration.between(entrada, salidaAlmuerzo).toMinutes()
                    + java.time.Duration.between(regresoAlmuerzo, salidaFinal).toMinutes();
        } else {
            minutos = java.time.Duration.between(entrada, salidaFinal).toMinutes();
            if (entrada.isBefore(LocalTime.of(13, 0)) && salidaFinal.isAfter(LocalTime.of(14, 0))) {
                minutos -= 60;
            }
        }

        double horas = Math.min(minutos / 60.0, 8.0);
        return BigDecimal.valueOf(Math.max(horas, 0)).setScale(2, RoundingMode.HALF_UP);
    }

    public static int calcularAtrasoEmpresa(LocalTime entrada) {
        if (entrada == null || !entrada.isAfter(LocalTime.of(8, 0))) {
            return 0;
        }
        return (int) java.time.Duration.between(LocalTime.of(8, 0), entrada).toMinutes();
    }

    public static int calcularAtrasoEmpresa(LocalTime entrada, LocalTime regresoAlmuerzo) {
        int atraso = calcularAtrasoEmpresa(entrada);
        if (regresoAlmuerzo != null && regresoAlmuerzo.isAfter(LocalTime.of(14, 0))) {
            atraso += (int) java.time.Duration.between(LocalTime.of(14, 0), regresoAlmuerzo).toMinutes();
        }
        return atraso;
    }

    public static int calcularSalidaAnticipadaEmpresa(LocalTime salida) {
        if (salida == null || !salida.isBefore(LocalTime.of(17, 0))) {
            return 0;
        }

        if (salida.isBefore(LocalTime.of(13, 0))) {
            int manana = (int) java.time.Duration.between(salida, LocalTime.of(13, 0)).toMinutes();
            return manana + 180;
        }

        if (salida.isBefore(LocalTime.of(14, 0))) {
            return 180;
        }

        return (int) java.time.Duration.between(salida, LocalTime.of(17, 0)).toMinutes();
    }

    public static int calcularSalidaAnticipadaEmpresa(LocalTime salidaAlmuerzo, LocalTime salidaFinal) {
        int minutos = 0;
        if (salidaAlmuerzo != null && salidaAlmuerzo.isBefore(LocalTime.of(13, 0))) {
            minutos += (int) java.time.Duration.between(salidaAlmuerzo, LocalTime.of(13, 0)).toMinutes();
        }
        minutos += calcularSalidaAnticipadaEmpresa(salidaFinal);
        return minutos;
    }

    public static boolean estaEnHorarioLaboral(LocalTime hora) {
        return hora != null
                && !hora.isBefore(LocalTime.of(8, 0))
                && !hora.isAfter(LocalTime.of(17, 0));
    }

    /** Valida que una cédula ecuatoriana sea de 10 dígitos numéricos. */
    public static boolean validarCedula(String cedula) {
        if (cedula == null || !cedula.matches("\\d{10}")) return false;
        int[] coef = {2,1,2,1,2,1,2,1,2};
        int suma = 0;
        for (int i = 0; i < 9; i++) {
            int val = Character.getNumericValue(cedula.charAt(i)) * coef[i];
            if (val >= 10) val -= 9;
            suma += val;
        }
        int verificador = Character.getNumericValue(cedula.charAt(9));
        int residuo = suma % 10;
        return (residuo == 0 ? 0 : 10 - residuo) == verificador;
    }
}
