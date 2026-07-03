package dao;

import conexion.ConexionMySQL;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;

public class DAOVerificar
{
    private Connection con;
    private PreparedStatement ps;

    public enum Resultado
    {
        OK,
        EXPIRADO,
        INCORRECTO,
        ERROR
    }

    public Resultado verificarCodigo(String correo, String codigo)
    {
        String sqlSeleccionar = 
            "SELECT nombre, "
                + "apellido_paterno, "
                + "apellido_materno, "
                + "password, codigo, "
                + "fecha_expiracion "
                + "FROM r_pendientes WHERE correo = ?";
        String sqlInsertar = 
            "INSERT INTO usuarios "
                + "(nombre, "
                + "apellido_paterno, "
                + "apellido_materno, "
                + "correo, password, "
                + "codigo, verificado, "
                + "activo, rol, estado) "
                + "VALUES (?, ?, ?, ?, ?, ?, 1, 1, 1, 'pendiente')";
        String sqlEliminar = "DELETE FROM r_pendientes WHERE correo = ?";

        try
        {
            con = ConexionMySQL.getConnection();
            con.setAutoCommit(false);

            ps = con.prepareStatement(sqlSeleccionar);
            ps.setString(1, correo);
            ResultSet rs = ps.executeQuery();

            if (!rs.next())
            {
                rs.close();
                ps.close();
                con.setAutoCommit(true);
                con.close();
                return Resultado.INCORRECTO;
            }

            String codigoGuardado = rs.getString("codigo");
            Timestamp expiracion = rs.getTimestamp("fecha_expiracion");
            String nombre = rs.getString("nombre");
            String apellidoPaterno = rs.getString("apellido_paterno");
            String apellidoMaterno = rs.getString("apellido_materno");
            String password = rs.getString("password");
            rs.close();
            ps.close();

            if (!codigoGuardado.equals(codigo))
            {
                con.setAutoCommit(true);
                con.close();
                return Resultado.INCORRECTO;
            }

            if (expiracion.before(new Timestamp(System.currentTimeMillis())))
            {
                con.setAutoCommit(true);
                con.close();
                return Resultado.EXPIRADO;
            }

            PreparedStatement psInsertar = con.prepareStatement(sqlInsertar);
            psInsertar.setString(1, nombre);
            psInsertar.setString(2, apellidoPaterno);
            psInsertar.setString(3, apellidoMaterno);
            psInsertar.setString(4, correo);
            psInsertar.setString(5, password);
            psInsertar.setString(6, codigo);
            psInsertar.executeUpdate();
            psInsertar.close();

            PreparedStatement psEliminar = con.prepareStatement(sqlEliminar);
            psEliminar.setString(1, correo);
            psEliminar.executeUpdate();
            psEliminar.close();

            con.commit();
            con.setAutoCommit(true);
            con.close();
            return Resultado.OK;
        }
        catch (SQLException e)
        {
            try
            {
                if (con != null)
                {
                    con.rollback();
                    con.setAutoCommit(true);
                    con.close();
                }
            }
            catch (SQLException ex)
            {
            }
            return Resultado.ERROR;
        }
    }
}