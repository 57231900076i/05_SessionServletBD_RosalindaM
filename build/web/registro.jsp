<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%
    String mensaje = (request.getAttribute("mensaje") != null) ? (String) request.getAttribute("mensaje") : "";
    String tipoMensaje = (request.getAttribute("tipoMensaje") != null) ? (String) request.getAttribute("tipoMensaje") : "error";
%>
<!DOCTYPE html>
<html>
    <head>
        <meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
        <title>Crear cuenta</title>
        <link rel="stylesheet" type="text/css" href="alumnos.css">
    </head>
    <body>
        <% if (!mensaje.isEmpty()) { %>
        <p class="mensaje mensaje-<%= tipoMensaje %>"><b><%= mensaje %></b></p>
        <% } %>
        <div id="form_registroU" class="caja">
            <h2>Crear cuenta</h2>
            <form method="post" action="SRegistro">
                <input type="hidden"   name="accion"            value="Registrar" />
                <input type="text"     class="campo" name="tfNombre"          placeholder="Nombre"            required />
                <input type="text"     class="campo" name="tfApellidoPaterno" placeholder="Apellido paterno"  required />
                <input type="text"     class="campo" name="tfApellidoMaterno" placeholder="Apellido materno"  required />
                <input type="email"    class="campo" name="tfCorreo"          placeholder="Correo"            required />
                <input type="password" class="campo" name="tfPassword"        placeholder="Contraseña"        required />
                <input type="submit"   class="boton" value="Registrarme" />
            </form>
            <p>¿Ya tienes cuenta? <a href="Sesion.jsp">Inicia sesión</a></p>
        </div>
    </body>
</html>