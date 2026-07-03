package dao;

import modelo.Sesion;
import conexion.ConexionMySQL;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

public class DAOUsuarios
{
    private Connection con;
    private PreparedStatement ps;
    private ResultSet rs;
    private Sesion sesion;

    public ArrayList<Sesion> listar()
    {
        ArrayList<Sesion> lista = new ArrayList<>();
        String sql = "SELECT * FROM usuarios ORDER BY id";
        try
        {
            con = ConexionMySQL.getConnection();
            ps  = con.prepareStatement(sql);
            rs  = ps.executeQuery();
            while (rs.next())
            {
                sesion = new Sesion();
                sesion.setId(rs.getInt("id"));
                sesion.setNombre(rs.getString("nombre"));
                sesion.setApellidoPaterno(rs.getString("apellido_paterno"));
                sesion.setApellidoMaterno(rs.getString("apellido_materno"));
                sesion.setCorreo(rs.getString("correo"));
                sesion.setVerificado(rs.getBoolean("verificado"));
                sesion.setActivo(rs.getBoolean("activo"));
                sesion.setRol(rs.getInt("rol"));
                sesion.setEstado(rs.getString("estado"));
                lista.add(sesion);
            }
            rs.close();
            ps.close();
            con.close();
        }
        catch (SQLException e)
        {
        }
        return lista;
    }

    public Sesion obtenerPorId(int id)
    {
        Sesion s = null;
        String sql = "SELECT * FROM usuarios WHERE id = ?";
        try
        {
            con = ConexionMySQL.getConnection();
            ps  = con.prepareStatement(sql);
            ps.setInt(1, id);
            rs  = ps.executeQuery();
            if (rs.next())
            {
                s = new Sesion();
                s.setId(rs.getInt("id"));
                s.setNombre(rs.getString("nombre"));
                s.setApellidoPaterno(rs.getString("apellido_paterno"));
                s.setApellidoMaterno(rs.getString("apellido_materno"));
                s.setCorreo(rs.getString("correo"));
                s.setVerificado(rs.getBoolean("verificado"));
                s.setActivo(rs.getBoolean("activo"));
                s.setRol(rs.getInt("rol"));
                s.setEstado(rs.getString("estado"));
            }
            rs.close();
            ps.close();
            con.close();
        }
        catch (SQLException e)
        {
        }
        return s;
    }

    public String mostrarUsuarios()
    {
        String r, fila;

        r = """
                <br><br>
                <table>
                    <caption>Usuarios registrados</caption>
                    <thead>
                        <tr>
                            <th>Nombre</th>
                            <th>Apellido paterno</th>
                            <th>Apellido materno</th>
                            <th>Correo</th>
                            <th>Correo verificado</th>
                            <th>Rol</th>
                            <th>Aprobación</th>
                            <th>Estado</th>
                            <th>Acciones</th>
                        </tr>
                    </thead>
                    <tbody>
            """;

        for (Sesion u : listar())
        {
            String verificadoTxt   = u.isVerificado() ? "Sí" : "No";
            String estadoActivoTxt = u.isActivo() ? "Activo" : "Desactivado";
            String accionActivoBoton = u.isActivo() ? "Desactivar" : "Activar";
            String rolTxt = (u.getRol() == 2) ? "Administrador" : "Usuario";

            String aprobacionTxt;
            String aprobacionClase;
            switch (u.getEstado())
            {
                case "aceptado" -> { aprobacionTxt = "Aceptado";  aprobacionClase = "badge-aceptado";  }
                case "rechazado" -> { aprobacionTxt = "Rechazado"; aprobacionClase = "badge-rechazado"; }
                default -> { aprobacionTxt = "Pendiente"; aprobacionClase = "badge-pendiente"; }
            }
            String aprobacion = "<span class=\"badge %s\">%s</span>".formatted(aprobacionClase, aprobacionTxt);

            String acciones;

            if ("aceptado".equals(u.getEstado()))
            {
                acciones = """
                    <div class="acciones">
                    <form method="post" action="SUsuarios" style="display:inline">
                        <input type="hidden" name="accion" value="%s"/>
                        <input type="hidden" name="tfId" value="%d"/>
                        <input type="submit" class="boton" value="%s">
                    </form>
                    <a href="SUsuarios?accion=Editar&tfId=%d" class="boton">Editar</a>
                    <form method="post" action="SUsuarios" style="display:inline"
                          onsubmit="return confirm('¿Eliminar a este usuario? Esta acción no se puede deshacer.');">
                        <input type="hidden" name="accion" value="Eliminar"/>
                        <input type="hidden" name="tfId" value="%d"/>
                        <input type="submit" class="boton" value="Eliminar">
                    </form>
                           </div>
                    """.formatted(accionActivoBoton, u.getId(), accionActivoBoton, u.getId(), u.getId());
            }
            else if ("rechazado".equals(u.getEstado()))
            {
                acciones = """
                    <div class="acciones">
                    <form method="post" action="SUsuarios" style="display:inline">
                        <input type="hidden" name="accion" value="Aceptar"/>
                        <input type="hidden" name="tfId" value="%d"/>
                        <input type="submit" class="boton" value="Aceptar">
                    </form>
                    <a href="SUsuarios?accion=Editar&tfId=%d" class="boton">Editar</a>
                    <form method="post" action="SUsuarios" style="display:inline"
                          onsubmit="return confirm('¿Eliminar a este usuario? Esta acción no se puede deshacer.');">
                        <input type="hidden" name="accion" value="Eliminar"/>
                        <input type="hidden" name="tfId" value="%d"/>
                        <input type="submit" class="boton" value="Eliminar">
                    </form>
                           </div>
                    """.formatted(u.getId(), u.getId(), u.getId());
            }
            else
            {
                acciones = """
                    <div class="acciones">
                    <form method="post" action="SUsuarios" style="display:inline">
                        <input type="hidden" name="accion" value="Aceptar"/>
                        <input type="hidden" name="tfId" value="%d"/>
                        <input type="submit" class="boton" value="Aceptar">
                    </form>
                    <form method="post" action="SUsuarios" style="display:inline">
                        <input type="hidden" name="accion" value="Rechazar"/>
                        <input type="hidden" name="tfId" value="%d"/>
                        <input type="submit" class="boton" value="Rechazar">
                    </form>
                    <a href="SUsuarios?accion=Editar&tfId=%d" class="boton">Editar</a>
                    <form method="post" action="SUsuarios" style="display:inline"
                          onsubmit="return confirm('¿Eliminar a este usuario? Esta acción no se puede deshacer.');">
                        <input type="hidden" name="accion" value="Eliminar"/>
                        <input type="hidden" name="tfId" value="%d"/>
                        <input type="submit" class="boton" value="Eliminar">
                    </form>
                           </div>
                    """.formatted(u.getId(), u.getId(), u.getId(), u.getId());
            }

            fila = """
                    <tr>
                        <td> %s </td>
                        <td> %s </td>
                        <td> %s </td>
                        <td> %s </td>
                        <td> %s </td>
                        <td> %s </td>
                        <td> %s </td>
                        <td> %s </td>
                        <td>
                            %s
                        </td>
                    </tr>
                    """;

            r = r + String.format(fila, u.getNombre(), u.getApellidoPaterno(),
                    u.getApellidoMaterno(), u.getCorreo(), verificadoTxt, rolTxt,
                    aprobacion, estadoActivoTxt, acciones);
        }

        r = r + """
                    </tbody>
                </table>
                """;

        return r;
    }

    public boolean cambiarAceptacion(int id, String estado)
    {
        String sql = "UPDATE usuarios SET estado = ? WHERE id = ?";
        try
        {
            con = ConexionMySQL.getConnection();
            ps  = con.prepareStatement(sql);
            ps.setString(1, estado);
            ps.setInt(2, id);
            ps.executeUpdate();
            ps.close();
            con.close();
        }
        catch (SQLException e)
        {
            return false;
        }
        return true;
    }

    public boolean cambiarEstado(int id, boolean activo)
    {
        String sql = "UPDATE usuarios SET activo = ? WHERE id = ?";
        try
        {
            con = ConexionMySQL.getConnection();
            ps  = con.prepareStatement(sql);
            ps.setBoolean(1, activo);
            ps.setInt(2, id);
            ps.executeUpdate();
            ps.close();
            con.close();
        }
        catch (SQLException e)
        {
        }
        return true;
    }

    public boolean actualizar(int id, String nombre, String apellidoPaterno,
                               String apellidoMaterno, String correo, int rol)
    {
        String sql = "UPDATE usuarios SET nombre = ?, apellido_paterno = ?, "
                   + "apellido_materno = ?, correo = ?, rol = ? WHERE id = ?";
        try
        {
            con = ConexionMySQL.getConnection();
            ps  = con.prepareStatement(sql);
            ps.setString(1, nombre);
            ps.setString(2, apellidoPaterno);
            ps.setString(3, apellidoMaterno);
            ps.setString(4, correo);
            ps.setInt(5, rol);
            ps.setInt(6, id);
            ps.executeUpdate();
            ps.close();
            con.close();
        }
        catch (SQLException e)
        {
            return false;
        }
        return true;
    }

    public boolean eliminar(int id)
    {
        String sql = "DELETE FROM usuarios WHERE id = ?";
        try
        {
            con = ConexionMySQL.getConnection();
            ps  = con.prepareStatement(sql);
            ps.setInt(1, id);
            ps.executeUpdate();
            ps.close();
            con.close();
        }
        catch (SQLException e)
        {
            return false;
        }
        return true;
    }
}