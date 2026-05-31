package sistema.model;

import java.time.LocalDate;

/**
 * Entidad Empleado.
 * tipo_jornada: COMPLETO (sueldo fijo 1500 USD) | PARCIAL (5 USD/hora)
 */
public class Empleado {

    public enum TipoJornada { COMPLETO, PARCIAL }

    private int          idEmpleado;
    private String       cedula;
    private String       nombres;
    private String       apellidos;
    private String       correo;
    private String       telefono;
    private String       cargo;
    private TipoJornada  tipoJornada;
    private LocalDate    fechaIngreso;
    private boolean      activo;
    private Integer      idUsuario;     // puede ser null

    public Empleado() {}

    // ── Getters / Setters ──────────────────────────────────────
    public int         getIdEmpleado()  { return idEmpleado; }
    public void        setIdEmpleado(int v){ idEmpleado = v; }

    public String      getCedula()      { return cedula; }
    public void        setCedula(String v){ cedula = v; }

    public String      getNombres()     { return nombres; }
    public void        setNombres(String v){ nombres = v; }

    public String      getApellidos()   { return apellidos; }
    public void        setApellidos(String v){ apellidos = v; }

    public String      getCorreo()      { return correo; }
    public void        setCorreo(String v){ correo = v; }

    public String      getTelefono()    { return telefono; }
    public void        setTelefono(String v){ telefono = v; }

    public String      getCargo()       { return cargo; }
    public void        setCargo(String v){ cargo = v; }

    public TipoJornada getTipoJornada() { return tipoJornada; }
    public void        setTipoJornada(TipoJornada v){ tipoJornada = v; }

    public LocalDate   getFechaIngreso(){ return fechaIngreso; }
    public void        setFechaIngreso(LocalDate v){ fechaIngreso = v; }

    public boolean     isActivo()       { return activo; }
    public void        setActivo(boolean v){ activo = v; }

    public Integer     getIdUsuario()   { return idUsuario; }
    public void        setIdUsuario(Integer v){ idUsuario = v; }

    public String      getNombreCompleto(){
        return nombres + " " + apellidos;
    }

    @Override
    public String toString(){ return cedula + " - " + getNombreCompleto(); }
}
