package com.bonuapp.controller;

import com.bonuapp.dao.PremioDAO;
import com.bonuapp.model.Premio;
import com.bonuapp.util.DatabaseConnection;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.BufferedReader;
import java.io.IOException;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.List;

@WebServlet("/api/premios/*")
public class PremioRestController extends HttpServlet {
    private final PremioDAO premioDAO = new PremioDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");

        List<Premio> lista = premioDAO.listarTodos();

        StringBuilder json = new StringBuilder("[");
        if (lista != null) {
            for (int i = 0; i < lista.size(); i++) {
                Premio p = lista.get(i);
                json.append("{");
                json.append("\"id\":").append(p.getIdPremio()).append(",");
                json.append("\"nombre_premio\":\"").append(escaparJson(p.getNombre())).append("\",");
                json.append("\"puntos_requeridos\":").append(p.getPuntosRequeridos());
                json.append("}");
                if (i < lista.size() - 1) {
                    json.append(",");
                }
            }
        }
        json.append("]");

        resp.getWriter().write(json.toString());
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        resp.setContentType("application/json; charset=UTF-8");

        String body = leerCuerpo(req);

        String accion = extraerValor(body, req, "accion");
        if (accion == null || accion.isBlank()) {
            String usuarioIdStr = extraerValor(body, req, "usuario_id");
            String premioIdStr = extraerValor(body, req, "premio_id");
            accion = (usuarioIdStr != null && premioIdStr != null) ? "canjear" : "registrar";
        }

        try (Connection conn = DatabaseConnection.getConnection()) {
            if ("canjear".equalsIgnoreCase(accion)) {
                int usuarioId = Integer.parseInt(extraerValorObligatorio(body, req, "usuario_id"));
                int premioId = Integer.parseInt(extraerValorObligatorio(body, req, "premio_id"));
                String comercio = extraerValor(body, req, "comercio");
                if (comercio == null || comercio.isBlank()) {
                    comercio = "BonuApp Aliados";
                }

                String montoStr = extraerValor(body, req, "monto");
                BigDecimal monto = (montoStr != null && !montoStr.isBlank())
                        ? new BigDecimal(montoStr)
                        : BigDecimal.ZERO;

                String codigoBono = extraerValor(body, req, "codigo_bono");
                if (codigoBono == null || codigoBono.isBlank()) {
                    codigoBono = "BONO-" + usuarioId + "-" + premioId + "-" + System.currentTimeMillis();
                }

                String sql = "INSERT INTO historial_bonos "
                        + "(usuario_id, premio_id, codigo_bono, comercio, monto, estado) "
                        + "VALUES (?, ?, ?, ?, ?, ?)";

                int bonoIdGenerado = -1;
                try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setInt(1, usuarioId);
                    ps.setInt(2, premioId);
                    ps.setString(3, codigoBono);
                    ps.setString(4, comercio);
                    ps.setBigDecimal(5, monto);
                    ps.setString(6, "Disponible para canje");
                    ps.executeUpdate();

                    try (ResultSet rs = ps.getGeneratedKeys()) {
                        if (rs.next()) {
                            bonoIdGenerado = rs.getInt(1);
                        }
                    }
                }

                resp.setStatus(HttpServletResponse.SC_CREATED);
                resp.getWriter().write("{"
                        + "\"ok\":true,"
                        + "\"accion\":\"canjear\","
                        + "\"historial_bono_id\":" + bonoIdGenerado + ","
                        + "\"codigo_bono\":\"" + escaparJson(codigoBono) + "\","
                        + "\"estado\":\"Disponible para canje\""
                        + "}");

            } else if ("registrar".equalsIgnoreCase(accion)) {
                String nombrePremio = extraerValor(body, req, "nombre_premio");
                if (nombrePremio == null || nombrePremio.isBlank()) {
                    nombrePremio = extraerValorObligatorio(body, req, "nombre");
                }
                int puntosRequeridos = Integer.parseInt(extraerValorObligatorio(body, req, "puntos_requeridos"));
                String descripcion = extraerValor(body, req, "descripcion");
                if (descripcion == null) {
                    descripcion = "";
                }

                String sql = "INSERT INTO premios (nombre_premio, puntos_requeridos, descripcion) VALUES (?, ?, ?)";
                int premioIdGenerado = -1;

                try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setString(1, nombrePremio);
                    ps.setInt(2, puntosRequeridos);
                    ps.setString(3, descripcion);
                    ps.executeUpdate();

                    try (ResultSet rs = ps.getGeneratedKeys()) {
                        if (rs.next()) {
                            premioIdGenerado = rs.getInt(1);
                        }
                    }
                }

                resp.setStatus(HttpServletResponse.SC_CREATED);
                resp.getWriter().write("{"
                        + "\"ok\":true,"
                        + "\"accion\":\"registrar\","
                        + "\"id\":" + premioIdGenerado + ","
                        + "\"nombre_premio\":\"" + escaparJson(nombrePremio) + "\","
                        + "\"puntos_requeridos\":" + puntosRequeridos
                        + "}");

            } else {
                resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                resp.getWriter().write("{\"ok\":false,\"error\":\"Acción no válida. Use 'registrar' o 'canjear'.\"}");
            }
        } catch (NumberFormatException e) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().write("{\"ok\":false,\"error\":\"Parámetro numérico inválido: " + escaparJson(e.getMessage()) + "\"}");
        } catch (IllegalArgumentException e) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().write("{\"ok\":false,\"error\":\"" + escaparJson(e.getMessage()) + "\"}");
        } catch (Exception e) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().write("{\"ok\":false,\"error\":\"Error en servidor/BD: " + escaparJson(e.getMessage()) + "\"}");
        }
    }

    @Override
    protected void doPut(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        resp.setContentType("application/json; charset=UTF-8");

        String body = leerCuerpo(req);

        try {
            int id = obtenerIdPremio(req, body);
            String nombrePremio = extraerValor(body, req, "nombre_premio");
            if (nombrePremio == null || nombrePremio.isBlank()) {
                nombrePremio = extraerValorObligatorio(body, req, "nombre");
            }
            int puntosRequeridos = Integer.parseInt(extraerValorObligatorio(body, req, "puntos_requeridos"));
            String descripcion = extraerValor(body, req, "descripcion");
            if (descripcion == null) {
                descripcion = "";
            }

            Premio premio = new Premio();
            premio.setIdPremio(id);
            premio.setNombre(nombrePremio);
            premio.setPuntosRequeridos(puntosRequeridos);
            premio.setDescripcion(descripcion);

            boolean actualizado = premioDAO.actualizarPremio(premio);

            if (!actualizado) {
                String sqlUpdate = "UPDATE premios SET nombre_premio = ?, puntos_requeridos = ?, descripcion = ? WHERE id = ?";
                try (Connection conn = DatabaseConnection.getConnection();
                     PreparedStatement ps = conn.prepareStatement(sqlUpdate)) {
                    ps.setString(1, nombrePremio);
                    ps.setInt(2, puntosRequeridos);
                    ps.setString(3, descripcion);
                    ps.setInt(4, id);
                    actualizado = ps.executeUpdate() > 0;
                }
            }

            if (actualizado) {
                resp.setStatus(HttpServletResponse.SC_OK);
                resp.getWriter().write("{"
                        + "\"ok\":true,"
                        + "\"accion\":\"actualizar\","
                        + "\"id\":" + id + ","
                        + "\"nombre_premio\":\"" + escaparJson(nombrePremio) + "\","
                        + "\"puntos_requeridos\":" + puntosRequeridos + ","
                        + "\"mensaje\":\"Premio actualizado correctamente\""
                        + "}");
            } else {
                resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
                resp.getWriter().write("{\"ok\":false,\"error\":\"No se encontró el premio con ID " + id + "\"}");
            }
        } catch (NumberFormatException e) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().write("{\"ok\":false,\"error\":\"ID o parámetro numérico inválido\"}");
        } catch (IllegalArgumentException e) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().write("{\"ok\":false,\"error\":\"" + escaparJson(e.getMessage()) + "\"}");
        } catch (Exception e) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().write("{\"ok\":false,\"error\":\"Error al actualizar premio: " + escaparJson(e.getMessage()) + "\"}");
        }
    }

    @Override
    protected void doDelete(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        resp.setContentType("application/json; charset=UTF-8");

        String body = leerCuerpo(req);

        try {
            int id = obtenerIdPremio(req, body);

            boolean eliminado = premioDAO.eliminarPremio(id);

            if (!eliminado) {
                String sqlDelete = "DELETE FROM premios WHERE id = ?";
                try (Connection conn = DatabaseConnection.getConnection();
                     PreparedStatement ps = conn.prepareStatement(sqlDelete)) {
                    ps.setInt(1, id);
                    eliminado = ps.executeUpdate() > 0;
                }
            }

            if (eliminado) {
                resp.setStatus(HttpServletResponse.SC_OK);
                resp.getWriter().write("{"
                        + "\"ok\":true,"
                        + "\"accion\":\"eliminar\","
                        + "\"id\":" + id + ","
                        + "\"mensaje\":\"Premio eliminado correctamente\""
                        + "}");
            } else {
                resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
                resp.getWriter().write("{\"ok\":false,\"error\":\"No se encontró el premio con ID " + id + "\"}");
            }
        } catch (NumberFormatException e) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().write("{\"ok\":false,\"error\":\"ID de premio inválido\"}");
        } catch (IllegalArgumentException e) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().write("{\"ok\":false,\"error\":\"" + escaparJson(e.getMessage()) + "\"}");
        } catch (Exception e) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().write("{\"ok\":false,\"error\":\"Error al eliminar premio: " + escaparJson(e.getMessage()) + "\"}");
        }
    }

    private int obtenerIdPremio(HttpServletRequest req, String body) {
        String pathInfo = req.getPathInfo();
        if (pathInfo != null && pathInfo.length() > 1) {
            String segmento = pathInfo.substring(1).split("/")[0].trim();
            if (!segmento.isEmpty()) {
                return Integer.parseInt(segmento);
            }
        }
        String idStr = extraerValor(body, req, "id");
        if (idStr == null || idStr.isBlank()) {
            idStr = extraerValor(body, req, "id_premio");
        }
        if (idStr == null || idStr.isBlank()) {
            throw new IllegalArgumentException("Debe indicar el id del premio en la URL (/api/premios/{id}) o en el JSON.");
        }
        return Integer.parseInt(idStr.trim());
    }

    private String leerCuerpo(HttpServletRequest req) throws IOException {
        StringBuilder sb = new StringBuilder();
        try (BufferedReader reader = req.getReader()) {
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line);
            }
        }
        return sb.toString().trim();
    }

    private String extraerValorObligatorio(String body, HttpServletRequest req, String clave) {
        String valor = extraerValor(body, req, clave);
        if (valor == null || valor.isBlank()) {
            throw new IllegalArgumentException("Falta el campo obligatorio: " + clave);
        }
        return valor.trim();
    }

    private String extraerValor(String body, HttpServletRequest req, String clave) {
        String param = req.getParameter(clave);
        if (param != null) {
            return param;
        }
        if (body == null || body.isEmpty()) {
            return null;
        }
        String patron = "\"" + clave + "\"";
        int idx = body.indexOf(patron);
        if (idx == -1) {
            return null;
        }
        int dosPuntos = body.indexOf(":", idx + patron.length());
        if (dosPuntos == -1) {
            return null;
        }
        int inicio = dosPuntos + 1;
        while (inicio < body.length() && Character.isWhitespace(body.charAt(inicio))) {
            inicio++;
        }
        if (inicio >= body.length()) {
            return null;
        }
        if (body.charAt(inicio) == '"') {
            int fin = body.indexOf('"', inicio + 1);
            return (fin != -1) ? body.substring(inicio + 1, fin) : null;
        } else {
            int fin = inicio;
            while (fin < body.length() && body.charAt(fin) != ',' && body.charAt(fin) != '}') {
                fin++;
            }
            String raw = body.substring(inicio, fin).trim();
            return "null".equalsIgnoreCase(raw) ? null : raw;
        }
    }

    private String escaparJson(String texto) {
        if (texto == null) return "";
        return texto.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}