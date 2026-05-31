package sistema.model;

/**
 * Entidad Usuario — perfiles ADMIN y EMPLEADO.
 */
public class Usuario {

    public enum Perfil { ADMIN, EMPLEADO }

    private int    idUsuario;
    private String username;
    private String passwordHash;
    private Perfil perfil;
    private boolean activo;

    public Usuario() {}

    public Usuario(int idUsuario, String username, String passwordHash,
                   Perfil perfil, boolean activo) {
        this.idUsuario    = idUsuario;
        this.username     = username;
        this.passwordHash = passwordHash;
        this.perfil       = perfil;
        this.activo       = activo;
    }

    // ── Getters / Setters ──────────────────────────────────────
    public int     getIdUsuario()    { return idUsuario; }
    public void    setIdUsuario(int v){ idUsuario = v; }

    public String  getUsername()     { return username; }
    public void    setUsername(String v){ username = v; }

    public String  getPasswordHash() { return passwordHash; }
    public void    setPasswordHash(String v){ passwordHash = v; }

    public Perfil  getPerfil()       { return perfil; }
    public void    setPerfil(Perfil v){ perfil = v; }

    public boolean isActivo()        { return activo; }
    public void    setActivo(boolean v){ activo = v; }

    public boolean isAdmin()         { return Perfil.ADMIN.equals(perfil); }

    @Override
    public String toString() { return username + " [" + perfil + "]"; }
}
