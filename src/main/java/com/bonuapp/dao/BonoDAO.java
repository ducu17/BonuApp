package com.bonuapp.dao;

import com.bonuapp.util.DatabaseConnection;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.sql.Types;

public class BonoDAO {

    public boolean registrarBono(int usuarioId, Integer premioId, String codigoBono, String comercio, double monto) {
        String sql = "INSERT INTO historial_bonos (usuario_id, premio_id, codigo_bono, comercio, monto) VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, usuarioId);
            if (premioId != null) {
                ps.setInt(2, premioId);
            } else {
                ps.setNull(2, Types.INTEGER);
            }
            ps.setString(3, codigoBono);
            ps.setString(4, comercio);
            ps.setBigDecimal(5, BigDecimal.valueOf(monto));

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public String listarBonosJson(Integer usuarioId) {
        StringBuilder sb = new StringBuilder("[");
        String sql = (usuarioId != null)
                ? "SELECT id, usuario_id, premio_id, codigo_bono, comercio, monto, estado, fecha_registro FROM historial_bonos WHERE usuario_id = ? ORDER BY id DESC"
                : "SELECT id, usuario_id, premio_id, codigo_bono, comercio, monto, estado, fecha_registro FROM historial_bonos ORDER BY id DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            if (usuarioId != null) {
                ps.setInt(1, usuarioId);
            }

            try (ResultSet rs = ps.executeQuery()) {
                boolean primero = true;
                while (rs.next()) {
                    if (!primero) {
                        sb.append(",");
                    }
                    primero = false;
                    sb.append("{")
                            .append("\"id\":").append(rs.getInt("id")).append(",")
                            .append("\"usuario_id\":").append(rs.getInt("usuario_id")).append(",")
                            .append("\"premio_id\":").append(rs.getObject("premio_id") != null ? rs.getInt("premio_id") : "null").append(",")
                            .append("\"codigo_bono\":\"").append(escaparTexto(rs.getString("codigo_bono"))).append("\",")
                            .append("\"comercio\":\"").append(escaparTexto(rs.getString("comercio"))).append("\",")
                            .append("\"monto\":").append(rs.getBigDecimal("monto") != null ? rs.getBigDecimal("monto") : 0).append(",")
                            .append("\"estado\":\"").append(escaparTexto(rs.getString("estado"))).append("\",")
                            .append("\"fecha_registro\":\"").append(escaparTexto(String.valueOf(rs.getTimestamp("fecha_registro")))).append("\"")
                            .append("}");
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        sb.append("]");
        return sb.toString();
    }

    public boolean actualizarEstadoBono(Integer id, String codigoBono, String nuevoEstado) {
        boolean porId = (id != null && id > 0);
        boolean porCodigo = (codigoBono != null && !codigoBono.isBlank());
        if (!porId && !porCodigo) {
            return false;
        }

        String sql = porId
                ? "UPDATE historial_bonos SET estado = ? WHERE id = ?"
                : "UPDATE historial_bonos SET estado = ? WHERE codigo_bono = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, nuevoEstado);
            if (porId) {
                ps.setInt(2, id);
            } else {
                ps.setString(2, codigoBono.trim());
            }

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean eliminarBono(Integer id, String codigoBono) {
        boolean porId = (id != null && id > 0);
        boolean porCodigo = (codigoBono != null && !codigoBono.isBlank());
        if (!porId && !porCodigo) {
            return false;
        }

        String sql = porId
                ? "DELETE FROM historial_bonos WHERE id = ?"
                : "DELETE FROM historial_bonos WHERE codigo_bono = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            if (porId) {
                ps.setInt(1, id);
            } else {
                ps.setString(1, codigoBono.trim());
            }

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    private String escaparTexto(String texto) {
        if (texto == null) {
            return "";
        }
        return texto.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}