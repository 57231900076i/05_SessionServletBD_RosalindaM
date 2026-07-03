package control;

import modelo.Sesion;
import dao.DAOSesion;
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

@WebServlet("/SSesion")
public class Servlet_sesion extends HttpServlet
{
    private DAOSesion dao;

    protected void processRequest(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException
    {
        response.setContentType("text/html;charset=UTF-8");
        HttpSession httpSesion = request.getSession();

        String mensaje = "";
        String tipoMensaje = "error";
        String destino = "/Sesion.jsp";

        try
        {
            String accion = request.getParameter("accion");

            if ("NuevaCuenta".equals(accion))
            {
                destino = "/registro.jsp";
            }
            else if ("Login".equals(accion))
            {
                String correo = request.getParameter("tfCorreo");
                String password = request.getParameter("tfPassword");

                dao = new DAOSesion();
                Sesion usuario = dao.login(correo, password);

                if (usuario == null)
                {
                    mensaje = "Correo o contraseña incorrectos.";
                    tipoMensaje = "error";
                    destino = "/Sesion.jsp";
                }
                else if (!usuario.isVerificado())
                {
                    mensaje = "Tu correo aún no ha sido verificado.";
                    tipoMensaje = "error";
                    request.setAttribute("correoRegistro", correo);
                    destino = "/verificar.jsp";
                }
                else if ("pendiente".equals(usuario.getEstado()))
                {
                    mensaje = "Tu cuenta está pendiente de aprobación por el administrador.";
                    tipoMensaje = "error";
                    destino = "/Sesion.jsp";
                }
                else if ("rechazado".equals(usuario.getEstado()))
                {
                    mensaje = "Tu solicitud de registro fue rechazada. Contacta al administrador.";
                    tipoMensaje = "error";
                    destino = "/Sesion.jsp";
                }
                else if (!usuario.isActivo())
                {
                    mensaje = "Tu cuenta está desactivada, contacta al administrador.";
                    tipoMensaje = "error";
                    destino = "/Sesion.jsp";
                }
                else
                {
                    httpSesion.setAttribute("usuario", usuario);
                    destino = (usuario.getRol() == 2) ? "/SUsuarios" : "/SAlumno";
                }
            }
            else
            {
                Object u = httpSesion.getAttribute("usuario");
                if (u instanceof Sesion s)
                {
                    destino = (s.getRol() == 2) ? "/SUsuarios" : "/SAlumno";
                }
                else
                {
                    destino = "/Sesion.jsp";
                }
            }

            request.setAttribute("mensaje", mensaje);
            request.setAttribute("tipoMensaje", tipoMensaje);

            RequestDispatcher rd = getServletContext().getRequestDispatcher(destino);
            rd.forward(request, response);
        }
        catch (IOException | ServletException ex)
        {
            ex.printStackTrace();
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
