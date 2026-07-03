package control;

import dao.DAOVerificar;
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

@WebServlet("/SVerificar")
public class Servlet_verificar extends HttpServlet
{
    protected void processRequest(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException
    {
        response.setContentType("text/html;charset=UTF-8");
        String mensaje = "";
        String tipoMensaje = "error";
        String destino = "/verificar.jsp";
        try
        {
            String accion = request.getParameter("accion");
            if ("Verificar".equals(accion))
            {
                String correo = request.getParameter("tfCorreo");
                String codigo = request.getParameter("tfCodigo");
                DAOVerificar daoVerificar = new DAOVerificar();
                DAOVerificar.Resultado resultado = daoVerificar.verificarCodigo(correo, codigo);

                switch (resultado)
                {
                    case OK:
                        mensaje = "Correo verificado correctamente. Tu cuenta quedará pendiente de aprobación por el administrador.";
                        tipoMensaje = "exito";
                        destino = "/Sesion.jsp";
                        break;
                    case EXPIRADO:
                        mensaje = "Tu código expiró. Da clic en \"Reenviar código\" para recibir uno nuevo.";
                        tipoMensaje = "error";
                        request.setAttribute("correoRegistro", correo);
                        destino = "/verificar.jsp";
                        break;
                    default:
                        mensaje = "Código incorrecto, inténtalo de nuevo.";
                        tipoMensaje = "error";
                        request.setAttribute("correoRegistro", correo);
                        destino = "/verificar.jsp";
                        break;
                }
            }
            else if ("Reenviar".equals(accion))
            {
                String correo = request.getParameter("tfCorreo");
                DAORegistro daoRegistro = new DAORegistro();
                boolean resultado = daoRegistro.reenviarCodigo(correo);

                response.setContentType("text/plain;charset=UTF-8");
                if (resultado)
                {
                    response.getWriter().write("OK");
                }
                else
                {
                    response.getWriter().write("ERROR");
                }
                return;
            }
            request.setAttribute("mensaje", mensaje);
            request.setAttribute("tipoMensaje", tipoMensaje);
            RequestDispatcher rd = getServletContext().getRequestDispatcher(destino);
            rd.forward(request, response);
        }
        catch (IOException | ServletException ex)
        {
            Logger.getLogger(Servlet_verificar.class.getName()).log(Level.SEVERE, null, ex);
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
