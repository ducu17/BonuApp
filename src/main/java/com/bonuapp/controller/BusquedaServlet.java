package com.bonuapp.controller;

import com.bonuapp.dao.BusquedaDAO;
import com.bonuapp.model.Busqueda;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

@WebServlet("/BusquedaServlet")
public class BusquedaServlet extends HttpServlet {

    private static final int PUNTOS_POR_BUSQUEDA = 10;
    private final BusquedaDAO busquedaDAO = new BusquedaDAO();

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");
        String termino = request.getParameter("termino");

        if (termino == null || termino.trim().isEmpty()) {
            response.sendRedirect("bono.jsp?error=termino_vacio");
            return;
        }

        HttpSession session = request.getSession(true);
        Object attrId = session.getAttribute("usuarioId");
        Integer usuarioId = null;

        if (attrId instanceof Integer) {
            usuarioId = (Integer) attrId;
        } else if (attrId != null) {
            try {
                usuarioId = Integer.parseInt(attrId.toString());
            } catch (NumberFormatException ignored) {
            }
        }

        if (usuarioId == null) {
            usuarioId = 10;
        }

        Busqueda busqueda = new Busqueda(usuarioId, termino.trim(), PUNTOS_POR_BUSQUEDA);
        boolean guardado = busquedaDAO.registrarBusquedaYSumarPuntos(busqueda);

        if (guardado) {
            response.sendRedirect("bono.jsp?busqueda=ok&puntos=" + PUNTOS_POR_BUSQUEDA);
        } else {
            response.sendRedirect("bono.jsp?error=error_guardar_busqueda");
        }
    }
}
