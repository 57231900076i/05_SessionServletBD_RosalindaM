package modelo;

public class Alumno 
{
    private int NL;
    private String Nombre;
    private String Paterno;
    private String Materno;
    
    public Alumno()
    {
        NL      =0;
        Nombre  ="";
        Paterno ="";
        Materno ="";
    }
    public Alumno (int NL, String Nombre, String Paterno, String Materno)
    {
        this.NL      = NL;
        this.Nombre  = Nombre;
        this.Paterno = Paterno;
        this.Materno = Materno;
    }

    public void setNL(int NL) 
    {
        this.NL = NL;
    }

    public void setNombre(String Nombre) 
    {
        this.Nombre = Nombre;
    }

    public void setPaterno(String Paterno) 
    {
        this.Paterno = Paterno;
    }

    public void setMaterno(String Materno) 
    {
        this.Materno = Materno;
    }

    public int getNL() 
    {
        return NL;
    }

    public String getNombre() 
    {
        return Nombre;
    }

    public String getPaterno() 
    {
        return Paterno;
    }

    public String getMaterno() 
    {
        return Materno;
    }
    
}