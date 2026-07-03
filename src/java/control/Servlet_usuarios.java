package control;

import modelo.Sesion;
import dao.DAOUsuarios;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import jakarta.servlet.http.HttpServlet;
import java.util.logging.Level;
import java.util.logging.Logger;

@WebServlet("/SUsuarios")
public class Servlet_usuarios extends HttpServlet
{
    private DAOUsuarios dao;

    protected void processRequest(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException
    {
        response.setContentType("text/html;charset=UTF-8");
        HttpSession httpSesion = request.getSession();

        Object sesionActual = httpSesion.getAttribute("usuario");
        if (!(sesionActual instanceof Sesion administrador) || administrador.getRol() != 2)
        {
            response.sendRedirect(request.getContextPath() + "/Sesion.jsp");
            return;
        }

        response.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
        response.setHeader("Pragma", "no-cache");
        response.setDateHeader("Expires", 0);

        String mensaje = "";
        String tipoMensaje = "exito";
        String destino = "/usuarios.jsp";

        try
        {
            String accion = request.getParameter("accion");

            if ("Activar".equals(accion) || "Desactivar".equals(accion))
            {
                int id = Integer.parseInt(request.getParameter("tfId"));
                dao = new DAOUsuarios();
                dao.cambiarEstado(id, "Activar".equals(accion));
                destino = "/usuarios.jsp";
            }
            else if ("Aceptar".equals(accion) || "Rechazar".equals(accion))
            {
                int id = Integer.parseInt(request.getParameter("tfId"));
                String nuevoEstado = "Aceptar".equals(accion) ? "aceptado" : "rechazado";
                dao = new DAOUsuarios();
                dao.cambiarAceptacion(id, nuevoEstado);
                destino = "/usuarios.jsp";
            }
            else if ("Eliminar".equals(accion))
            {
                int id = Integer.parseInt(request.getParameter("tfId"));
                dao = new DAOUsuarios();
                dao.eliminar(id);
                destino = "/usuarios.jsp";
            } 
            else if ("Editar".equals(accion)) 
            {
                int id = Integer.parseInt(request.getParameter("tfId"));
                dao = new DAOUsuarios();
                Sesion editado = dao.obtenerPorId(id);
                request.setAttribute("editado", editado);
                destino = "/usuarios.jsp";
            } 
            else if ("EditarGuardar".equals(accion)) 
            {
                int id = Integer.parseInt(request.getParameter("tfId"));
                String nombre = request.getParameter("nombre");
                String apellidoPaterno = request.getParameter("apellidoPaterno");
                String apellidoMaterno = request.getParameter("apellidoMaterno");
                String correo = request.getParameter("correo");
                int rol = Integer.parseInt(request.getParameter("rol"));

                dao = new DAOUsuarios();
                boolean ok = dao.actualizar(id, nombre, apellidoPaterno, apellidoMaterno, correo, rol);

                mensaje = ok ? "Usuario actualizado correctamente." : "No se pudo actualizar el usuario.";
                tipoMensaje = ok ? "exito" : "error";
                destino = "/usuarios.jsp";
            }
            else
            {
                destino = "/usuarios.jsp";
            }

            request.setAttribute("mensaje", mensaje);
            request.setAttribute("tipoMensaje", tipoMensaje);

            RequestDispatcher rd = getServletContext().getRequestDispatcher(destino);
            rd.forward(request, response);
        }
        catch (IOException | ServletException ex)
        {
            Logger.getLogger(Servlet_usuarios.class.getName()).log(Level.SEVERE, null, ex);
        }
    }

    // <editor-fold defaultstate="collapsed" desc="HttpServlet methods. Click on the + sign on the left to edit the code.">
    /**
     * Handles the HTTP <code>GET</code> method.
     *
     * @param request servlet request
     * @param response servlet response
     * @throws ServletException if a servlet-specific error occurs
     * @throws IOException if an I/O error occurs
     */
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        processRequest(request, response);
    }

    /**
     * Handles the HTTP <code>POST</code> method.
     *
     * @param request servlet request
     * @param response servlet response
     * @throws ServletException if a servlet-specific error occurs
     * @throws IOException if an I/O error occurs
     */
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        processRequest(request, response);
    }

    /**
     * Returns a short description of the servlet.
     *
     * @return a String containing servlet description
     */
    @Override
    public String getServletInfo() {
        return "Short description";
    }// </editor-fold>

}
