package control;

import modelo.Sesion;
import dao.DAORegistro;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import jakarta.servlet.http.HttpServlet;
import java.util.logging.Level;
import java.util.logging.Logger;

@WebServlet("/SRegistro")
public class Servlet_registro extends HttpServlet
{
    private Sesion sesion;
    private DAORegistro dao;

    protected void processRequest(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException
    {
        response.setContentType("text/html;charset=UTF-8");

        String mensaje = "";
        String tipoMensaje = "error";
        String destino = "/registro.jsp";

        try
        {
            String accion = request.getParameter("accion");

            if ("Registrar".equals(accion))
            {
                sesion = new Sesion();
                sesion.setNombre(request.getParameter("tfNombre"));
                sesion.setApellidoPaterno(request.getParameter("tfApellidoPaterno"));
                sesion.setApellidoMaterno(request.getParameter("tfApellidoMaterno"));
                sesion.setCorreo(request.getParameter("tfCorreo"));
                sesion.setPassword(request.getParameter("tfPassword"));

                dao = new DAORegistro();
                if (dao.registrar(sesion))
                {
                    mensaje = "Te enviamos un código de verificación a tu correo.";
                    tipoMensaje = "exito";
                    request.setAttribute("correoRegistro", sesion.getCorreo());
                    destino = "/verificar.jsp";
                }
                else
                {
                    mensaje = "No se pudo completar el registro. ¿El correo ya está registrado?";
                    tipoMensaje = "error";
                    destino = "/registro.jsp";
                }
            }

            request.setAttribute("mensaje", mensaje);
            request.setAttribute("tipoMensaje", tipoMensaje);

            RequestDispatcher rd = getServletContext().getRequestDispatcher(destino);
            rd.forward(request, response);
        }
        catch (IOException | ServletException ex)
        {
            Logger.getLogger(Servlet_registro.class.getName()).log(Level.SEVERE, null, ex);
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
