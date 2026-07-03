<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="modelo.Sesion"%>
<%
    Sesion usuarioActivo = (Sesion) session.getAttribute("usuario");
    if (usuarioActivo != null)
    {
        response.sendRedirect("admin".equals(usuarioActivo.getRol()) ? "SUsuarios" : "SAlumno");
        return;
    }
    response.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
    response.setHeader("Pragma", "no-cache");
    response.setDateHeader("Expires", 0);
%>
<%
    String mensaje = (request.getAttribute("mensaje") != null) ? (String) request.getAttribute("mensaje") : "";
    String tipoMensaje = (request.getAttribute("tipoMensaje") != null) ? (String) request.getAttribute("tipoMensaje") : "error";
%>
<!DOCTYPE html>
<html>
    <head>
        <meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
        <title>Inicio de sesión</title>
        <link rel="stylesheet" type="text/css" href="alumnos.css">
    </head>
    <body>
        <% if (!mensaje.isEmpty()) { %>
        <p class="mensaje mensaje-<%= tipoMensaje %>"><b><%= mensaje %></b></p>
        <% } %>
        <div id="form_login" class="caja">
            <h2>Iniciar sesión</h2>
            <form method="post" action="SSesion">
                <input type="hidden"   name="accion"     value="Login" />
                <input type="email"    class="campo"     name="tfCorreo"   placeholder="Correo"     required />
                <input type="password" class="campo"     name="tfPassword" placeholder="Contraseña" required />
                <input type="submit"   class="boton"     value="Entrar" />
            </form>
            <p>¿No tienes cuenta? <a href="SSesion?accion=NuevaCuenta">Regístrate</a></p>
        </div>
    </body>
</html>