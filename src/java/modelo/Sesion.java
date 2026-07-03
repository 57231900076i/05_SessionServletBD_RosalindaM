package modelo;
public class Sesion
{
    private int id;
    private String nombre;
    private String apellidoPaterno;
    private String apellidoMaterno;
    private String correo;
    private String password;
    private String codigo;
    private boolean verificado;
    private boolean activo;
    private int rol;
    private String estado;
    public Sesion()
    {
        id = 0;
        nombre = "";
        apellidoPaterno = "";
        apellidoMaterno = "";
        correo = "";
        password = "";
        codigo = "";
        verificado = false;
        activo = true;
        rol = 1;
        estado = "pendiente";
    }
    public Sesion(int id, String nombre, String apellidoPaterno, String apellidoMaterno,
                  String correo, String password, String codigo,
                  boolean verificado, boolean activo, int rol, String estado)
    {
        this.id = id;
        this.nombre = nombre;
        this.apellidoPaterno = apellidoPaterno;
        this.apellidoMaterno = apellidoMaterno;
        this.correo = correo;
        this.password = password;
        this.codigo = codigo;
        this.verificado = verificado;
        this.activo = activo;
        this.rol = rol;
        this.estado = estado;
    }
    public int getId()
    {
        return id;
    }
    public void setId(int id)
    {
        this.id = id;
    }
    public String getNombre()
    {
        return nombre;
    }
    public void setNombre(String nombre)
    {
        this.nombre = nombre;
    }
    public String getApellidoPaterno()
    {
        return apellidoPaterno;
    }
    public void setApellidoPaterno(String apellidoPaterno)
    {
        this.apellidoPaterno = apellidoPaterno;
    }
    public String getApellidoMaterno()
    {
        return apellidoMaterno;
    }
    public void setApellidoMaterno(String apellidoMaterno)
    {
        this.apellidoMaterno = apellidoMaterno;
    }
    public String getCorreo()
    {
        return correo;
    }
    public void setCorreo(String correo)
    {
        this.correo = correo;
    }
    public String getPassword()
    {
        return password;
    }
    public void setPassword(String password)
    {
        this.password = password;
    }
    public String getCodigo()
    {
        return codigo;
    }
    public void setCodigo(String codigo)
    {
        this.codigo = codigo;
    }
    public boolean isVerificado()
    {
        return verificado;
    }
    public void setVerificado(boolean verificado)
    {
        this.verificado = verificado;
    }
    public boolean isActivo()
    {
        return activo;
    }
    public void setActivo(boolean activo)
    {
        this.activo = activo;
    }
    public int getRol()
    {
        return rol;
    }
    public void setRol(int rol)
    {
        this.rol = rol;
    }
    public String getEstado()
    {
        return estado;
    }
    public void setEstado(String estado)
    {
        this.estado = estado;
    }
}