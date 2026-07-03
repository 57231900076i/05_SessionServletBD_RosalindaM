package dao;

import modelo.Sesion;
import conexion.ConexionMySQL;
import seguridad.Seguridad;
import java.io.UnsupportedEncodingException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.Properties;
import java.util.Random;
import jakarta.mail.Authenticator;
import jakarta.mail.Message;
import jakarta.mail.MessagingException;
import jakarta.mail.PasswordAuthentication;
import jakarta.mail.Session;
import jakarta.mail.Transport;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;

public class DAORegistro
{
    private Connection con;
    private PreparedStatement ps;

    private static final String CORREO_ENVIO = "rmh121220@gmail.com";
    private static final String PASSWORD_ENVIO = "rsumcdavwqgdryps";
    private static final String NOMBRE_REMITENTE = "Inicio de sesión alumnos";
    private static final int SEGUNDOS_EXPIRACION = 70;

    public boolean registrar(Sesion sesion)
    {
        if (correoExisteEnUsuarios(sesion.getCorreo()))
        {
            return false;
        }

        String codigo = generarCodigo();
        sesion.setCodigo(codigo);

        String salt = Seguridad.generarSalt();
        String hash = Seguridad.hashPassword(sesion.getPassword(), salt);
        String passwordGuardado = salt + ":" + hash;

        Timestamp expiracion = Timestamp.valueOf(LocalDateTime.now().plusSeconds(SEGUNDOS_EXPIRACION));

        String sql = "INSERT INTO r_pendientes (nombre, apellido_paterno, apellido_materno, correo, password, codigo, fecha_expiracion) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?) "
                   + "ON DUPLICATE KEY UPDATE nombre = VALUES(nombre), apellido_paterno = VALUES(apellido_paterno), apellido_materno = "
                   + "VALUES(apellido_materno), password = VALUES(password), codigo = VALUES(codigo), fecha_expiracion = VALUES(fecha_expiracion)";

        try
        {
            con = ConexionMySQL.getConnection();
            ps = con.prepareStatement(sql);
            ps.setString(1, sesion.getNombre());
            ps.setString(2, sesion.getApellidoPaterno());
            ps.setString(3, sesion.getApellidoMaterno());
            ps.setString(4, sesion.getCorreo());
            ps.setString(5, passwordGuardado);
            ps.setString(6, codigo);
            ps.setTimestamp(7, expiracion);
            ps.executeUpdate();
            ps.close();
            con.close();
        }
        catch (SQLException e)
        {
            return false;
        }

        enviarCorreo(sesion.getCorreo(), sesion.getNombre(), codigo);
        return true;
    }

    public boolean reenviarCodigo(String correo)
    {
        String nombre = obtenerNombrePendiente(correo);
        if (nombre == null)
        {
            return false;
        }

        String nuevoCodigo = generarCodigo();
        Timestamp nuevaExpira = Timestamp.valueOf(LocalDateTime.now().plusSeconds(SEGUNDOS_EXPIRACION));

        String sql = "UPDATE r_pendientes SET codigo = ?, fecha_expiracion = ? WHERE correo = ?";

        try
        {
            con = ConexionMySQL.getConnection();
            ps = con.prepareStatement(sql);
            ps.setString(1, nuevoCodigo);
            ps.setTimestamp(2, nuevaExpira);
            ps.setString(3, correo);
            int filas = ps.executeUpdate();
            ps.close();
            con.close();

            if (filas == 0)
            {
                return false;
            }
        }
        catch (SQLException e)
        {
            return false;
        }

        enviarCorreo(correo, nombre, nuevoCodigo);
        return true;
    }

    private String obtenerNombrePendiente(String correo)
    {
        String sql = "SELECT nombre FROM r_pendientes WHERE correo = ?";
        String nombre = null;

        try
        {
            con = ConexionMySQL.getConnection();
            ps = con.prepareStatement(sql);
            ps.setString(1, correo);
            ResultSet rs = ps.executeQuery();
            if (rs.next())
            {
                nombre = rs.getString("nombre");
            }
            rs.close();
            ps.close();
            con.close();
        }
        catch (SQLException e)
        {
        }

        return nombre;
    }

    private boolean correoExisteEnUsuarios(String correo)
    {
        String sql = "SELECT 1 FROM usuarios WHERE correo = ?";
        boolean existe = false;

        try
        {
            con = ConexionMySQL.getConnection();
            ps = con.prepareStatement(sql);
            ps.setString(1, correo);
            ResultSet rs = ps.executeQuery();
            existe = rs.next();
            rs.close();
            ps.close();
            con.close();
        }
        catch (SQLException e)
        {
        }

        return existe;
    }

    private String generarCodigo()
    {
        Random r = new Random();
        int codigo = 100000 + r.nextInt(900000);
        return String.valueOf(codigo);
    }

    private void enviarCorreo(String destino, String nombre, String codigo)
    {
        Properties props = new Properties();
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true");
        props.put("mail.smtp.host", "smtp.gmail.com");
        props.put("mail.smtp.port", "587");

        Session session = Session.getInstance(props, new Authenticator()
        {
            @Override
            protected PasswordAuthentication getPasswordAuthentication()
            {
                return new PasswordAuthentication(CORREO_ENVIO, PASSWORD_ENVIO);
            }
        });

        try
        {
            Message mensaje = new MimeMessage(session);
            mensaje.setFrom(new InternetAddress(CORREO_ENVIO, NOMBRE_REMITENTE));
            mensaje.setRecipients(Message.RecipientType.TO, InternetAddress.parse(destino));
            mensaje.setSubject("Verifica tu correo");

            String cuerpoHtml = """
                <html>
                <body style="font-family: Arial, sans-serif;">
                    <p>Hola <strong>%s</strong>,</p>
                    <p>Tu código de verificación es:</p>
                    <h2 style="color:#2c3e50;">%s</h2>
                    <p>Ingresa este código en la página de registro para activar tu cuenta.</p>
                </body>
                </html>
                """.formatted(nombre, codigo);

            mensaje.setContent(cuerpoHtml, "text/html; charset=UTF-8");
            Transport.send(mensaje);
        }
        catch (MessagingException | UnsupportedEncodingException e)
        {
            System.out.println("No se pudo enviar el correo: " + e.getMessage());
        }
    }
}