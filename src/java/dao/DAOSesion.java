package dao;

import modelo.Sesion;
import conexion.ConexionMySQL;
import seguridad.Seguridad;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class DAOSesion
{
    private Connection con;
    private PreparedStatement ps;
    private ResultSet rs;
    private Sesion sesion;

    public Sesion login(String correo, String password)
    {
        sesion = null;
        String sql = "SELECT * FROM usuarios WHERE correo = ?";
        try
        {
            con = ConexionMySQL.getConnection();
            ps  = con.prepareStatement(sql);
            ps.setString(1, correo);
            rs = ps.executeQuery();
            if (rs.next())
            {
                String passwordGuardado = rs.getString("password");
                String[] partes = passwordGuardado.split(":", 2);
                String salt = partes[0];
                String hashGuardado = partes[1];
                String hashIngresado = Seguridad.hashPassword(password, salt);

                if (hashGuardado.equals(hashIngresado))
                {
                    sesion = new Sesion();
                    sesion.setId(rs.getInt("id"));
                    sesion.setNombre(rs.getString("nombre"));
                    sesion.setApellidoPaterno(rs.getString("apellido_paterno"));
                    sesion.setApellidoMaterno(rs.getString("apellido_materno"));
                    sesion.setCorreo(rs.getString("correo"));
                    sesion.setPassword(passwordGuardado);
                    sesion.setCodigo(rs.getString("codigo"));
                    sesion.setVerificado(rs.getBoolean("verificado"));
                    sesion.setActivo(rs.getBoolean("activo"));
                    sesion.setRol(rs.getInt("rol"));
                    sesion.setEstado(rs.getString("estado"));
                }
            }
            rs.close();
            ps.close();
            con.close();
        }
        catch (SQLException e)
        {
        }
        return sesion;
    }
}