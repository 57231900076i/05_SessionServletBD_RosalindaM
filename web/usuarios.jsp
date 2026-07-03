<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="modelo.Sesion"%>
<%@page import="dao.DAOUsuarios"%>
<%
    Sesion usuario = (Sesion) session.getAttribute("usuario");
    if (usuario == null)
    {
        response.sendRedirect("SSesion.jsp");
        return;
    }
    if (usuario.getRol() != 2)
    {
        response.sendRedirect("SAlumno");
        return;
    }
    response.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
    response.setHeader("Pragma", "no-cache");
    response.setDateHeader("Expires", 0);
%>

<%!
    DAOUsuarios dao = new DAOUsuarios();
%>

<%
    String mensaje = (request.getAttribute("mensaje") != null) ? (String) request.getAttribute("mensaje") : "";
    String tipoMensaje = (request.getAttribute("tipoMensaje") != null) ? (String) request.getAttribute("tipoMensaje") : "error";
    Sesion editado = (Sesion) request.getAttribute("editado");
%>
<!DOCTYPE html>
<html>
    <head>
        <meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
        <title>Usuarios</title>
        <link rel="stylesheet" type="text/css" href="alumnos.css">
    </head>
    <body>
        <%
            if (!mensaje.isEmpty())
            {
        %>
        <p class="mensaje mensaje-<%= tipoMensaje %>"><b><%= mensaje %></b></p>
        <%
            }
        %>
        <p><a href="SLogout" class="salir">Cerrar sesión</a></p>
        <%
            if (editado != null)
            {
        %>
        <div class="form-editar">
            <h2>Editar usuario</h2>
            <form method="post" action="SUsuarios">
                <input type="hidden" name="accion" value="EditarGuardar"/>
                <input type="hidden" name="tfId" value="<%= editado.getId() %>"/>
                <div class="campo">
                    <label>Nombre</label>
                    <input type="text" name="nombre" value="<%= editado.getNombre() %>" required>
                </div>
                <div class="campo">
                    <label>Apellido paterno</label>
                    <input type="text" name="apellidoPaterno" value="<%= editado.getApellidoPaterno() %>" required>
                </div>
                <div class="campo">
                    <label>Apellido materno</label>
                    <input type="text" name="apellidoMaterno" value="<%= editado.getApellidoMaterno() %>">
                </div>
                <div class="campo">
                    <label>Correo</label>
                    <input type="email" name="correo" value="<%= editado.getCorreo() %>" required>
                </div>
                <div class="campo">
                    <label>Rol</label>
                    <select name="rol">
                        <option value="1" <%= editado.getRol() == 1 ? "selected" : "" %>>Usuario</option>
                        <option value="2" <%= editado.getRol() == 2 ? "selected" : "" %>>Administrador</option>
                    </select>
                </div>
                <div class="acciones-form">
                    <input type="submit" class="boton" value="Modificar">
                    <a href="usuarios.jsp" class="boton">Cancelar</a>
                </div>
            </form>
        </div>
        <%
            }
        %>
        <%= dao.mostrarUsuarios() %>
    </body>
</html>