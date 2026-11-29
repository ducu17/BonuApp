package com.bonuapp.controller;

import com.bonuapp.dao.BonoDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.concurrent.ThreadLocalRandom;

@WebServlet(urlPatterns = {"/BonoServlet", "/api/bonos/generar", "/api/generar-bono"})
public class BonoServlet extends HttpServlet {

    private final BonoDAO bonoDAO = new BonoDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        resp.setContentType("application/json; charset=UTF-8");

        Integer usuarioId = null;
        String usuarioParam = req.getParameter("usuario_id");
        if (usuarioParam != null && !usuarioParam.isBlank()) {
            try {
                usuarioId = Integer.parseInt(usuarioParam.replaceAll("[^0-9]", ""));
            } catch (NumberFormatException ignored) {
                usuarioId = null;
            }
        }

        String bonosJson = bonoDAO.listarBonosJson(usuarioId);
        resp.setStatus(HttpServletResponse.SC_OK);
        try (PrintWriter out = resp.getWriter()) {
            out.print("{\"status\":\"exito\",\"bonos\":" + bonosJson + "}");
            out.flush();
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        resp.setContentType("application/json; charset=UTF-8");

        String body = leerCuerpo(req);

        String tienda = extraerValorJson(body, "tienda");
        if (tienda.isEmpty()) {
            tienda = extraerValorJson(body, "comercio");
        }
        if (tienda.isEmpty()) {
            String paramTienda = req.getParameter("tienda");
            tienda = (paramTienda != null && !paramTienda.isBlank()) ? paramTienda.trim() : "Tienda Aliada";
        }

        String valorRaw = extraerValorJson(body, "valor");
        int valor = 0;
        try {
            if (!valorRaw.isEmpty()) {
                valor = Integer.parseInt(valorRaw.replaceAll("[^0-9]", ""));
            } else if (req.getParameter("valor") != null) {
                valor = Integer.parseInt(req.getParameter("valor").replaceAll("[^0-9]", ""));
            }
        } catch (NumberFormatException ignored) {
            valor = 0;
        }

        int usuarioId = 3;
        String usuarioRaw = extraerValorJson(body, "usuario_id");
        if (!usuarioRaw.isEmpty()) {
            try {
                usuarioId = Integer.parseInt(usuarioRaw.replaceAll("[^0-9]", ""));
            } catch (NumberFormatException ignored) {
            }
        }

        Integer premioId = 1;
        String premioRaw = extraerValorJson(body, "premio_id");
        if (!premioRaw.isEmpty()) {
            try {
                premioId = Integer.parseInt(premioRaw.replaceAll("[^0-9]", ""));
            } catch (NumberFormatException ignored) {
                premioId = null;
            }
        }

        double monto = valor;
        if (monto <= 0) {
            String montoRaw = extraerValorJson(body, "monto");
            if (!montoRaw.isEmpty()) {
                try {
                    monto = Double.parseDouble(montoRaw.replaceAll("[^0-9.]", ""));
                } catch (NumberFormatException ignored) {
                    monto = 0.0;
                }
            }
        }

        int numeroAleatorio = ThreadLocalRandom.current().nextInt(100000, 999999);
        String codigoBono = "BONU-" + numeroAleatorio;

        boolean guardado = bonoDAO.registrarBono(usuarioId, premioId, codigoBono, tienda, monto);
        if (!guardado) {
            System.err.println("No se pudo insertar el bono en historial_bonos para usuario_id=" + usuarioId);
        }

        resp.setStatus(HttpServletResponse.SC_OK);
        String jsonRespuesta = String.format(
                "{\"status\":\"exito\",\"guardado\":%s,\"codigo\":\"%s\",\"tienda\":\"%s\",\"valor\":%d}",
                guardado,
                escaparJson(codigoBono),
                escaparJson(tienda),
                valor
        );

        try (PrintWriter out = resp.getWriter()) {
            out.print(jsonRespuesta);
            out.flush();
        }
    }

    @Override
    protected void doPut(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        resp.setContentType("application/json; charset=UTF-8");

        String body = leerCuerpo(req);
        Integer id = extraerEnteroOpcional(body, req.getParameter("id"), "id");
        String codigoBono = extraerValorJson(body, "codigo_bono");
        if (codigoBono.isEmpty() && req.getParameter("codigo_bono") != null) {
            codigoBono = req.getParameter("codigo_bono").trim();
        }

        String nuevoEstado = extraerValorJson(body, "estado");
        if (nuevoEstado.isEmpty() && req.getParameter("estado") != null) {
            nuevoEstado = req.getParameter("estado").trim();
        }
        if (nuevoEstado.isEmpty()) {
            nuevoEstado = "Canjeado";
        }

        boolean actualizado = bonoDAO.actualizarEstadoBono(id, codigoBono, nuevoEstado);
        resp.setStatus(actualizado ? HttpServletResponse.SC_OK : HttpServletResponse.SC_NOT_FOUND);

        try (PrintWriter out = resp.getWriter()) {
            out.print(String.format(
                    "{\"status\":\"%s\",\"actualizado\":%s,\"estado\":\"%s\"}",
                    actualizado ? "exito" : "no_encontrado",
                    actualizado,
                    escaparJson(nuevoEstado)
            ));
            out.flush();
        }
    }

    @Override
    protected void doDelete(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        resp.setContentType("application/json; charset=UTF-8");

        String body = leerCuerpo(req);
        Integer id = extraerEnteroOpcional(body, req.getParameter("id"), "id");
        String codigoBono = extraerValorJson(body, "codigo_bono");
        if (codigoBono.isEmpty() && req.getParameter("codigo_bono") != null) {
            codigoBono = req.getParameter("codigo_bono").trim();
        }

        boolean eliminado = bonoDAO.eliminarBono(id, codigoBono);
        resp.setStatus(eliminado ? HttpServletResponse.SC_OK : HttpServletResponse.SC_NOT_FOUND);

        try (PrintWriter out = resp.getWriter()) {
            out.print(String.format(
                    "{\"status\":\"%s\",\"eliminado\":%s}",
                    eliminado ? "exito" : "no_encontrado",
                    eliminado
            ));
            out.flush();
        }
    }

    private String leerCuerpo(HttpServletRequest req) throws IOException {
        StringBuilder sb = new StringBuilder();
        try (BufferedReader reader = req.getReader()) {
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line);
            }
        }
        return sb.toString();
    }

    private Integer extraerEnteroOpcional(String body, String paramVal, String clave) {
        String raw = extraerValorJson(body, clave);
        if (raw.isEmpty() && paramVal != null && !paramVal.isBlank()) {
            raw = paramVal.trim();
        }
        if (raw.isEmpty()) {
            return null;
        }
        try {
            return Integer.parseInt(raw.replaceAll("[^0-9]", ""));
        } catch (NumberFormatException ignored) {
            return null;
        }
    }

    private String extraerValorJson(String json, String clave) {
        if (json == null || json.isEmpty()) {
            return "";
        }
        String patron = "\"" + clave + "\"";
        int idxClave = json.indexOf(patron);
        if (idxClave == -1) {
            return "";
        }
        int idxDosPuntos = json.indexOf(":", idxClave + patron.length());
        if (idxDosPuntos == -1) {
            return "";
        }
        String resto = json.substring(idxDosPuntos + 1).trim();
        if (resto.startsWith("\"")) {
            int finComilla = resto.indexOf("\"", 1);
            return finComilla > 1 ? resto.substring(1, finComilla).trim() : "";
        }
        int finToken = 0;
        while (finToken < resto.length()
                && resto.charAt(finToken) != ','
                && resto.charAt(finToken) != '}') {
            finToken++;
        }
        return resto.substring(0, finToken).trim();
    }

    private String escaparJson(String texto) {
        if (texto == null) {
            return "";
        }
        return texto.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}