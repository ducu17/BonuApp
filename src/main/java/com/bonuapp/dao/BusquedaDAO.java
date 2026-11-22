package com.bonuapp.dao;

import com.bonuapp.model.Busqueda;
import com.bonuapp.util.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class BusquedaDAO {

    public boolean registrarBusquedaYSumarPuntos(Busqueda busqueda) {
        String sqlVerificarUsuario = "SELECT id FROM usuarios WHERE id = ?";
        String sqlBusqueda = "INSERT INTO busquedas (usuario_id, termino_busqueda, puntos_generados) VALUES (?, ?, ?)";
        String sqlHistorial = "INSERT INTO historial_puntos (usuario_id, puntos, tipo_operacion) VALUES (?, ?, 'BUSQUEDA')";

        Connection conn = null;
        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false);

            try (PreparedStatement ps0 = conn.prepareStatement(sqlVerificarUsuario)) {
                ps0.setInt(1, busqueda.getUsuarioId());
                try (java.sql.ResultSet rs = ps0.executeQuery()) {
                    if (!rs.next()) {
                        throw new SQLException("Usuario no encontrado con id: " + busqueda.getUsuarioId());
                    }
                }
            }

            try (PreparedStatement ps1 = conn.prepareStatement(sqlBusqueda)) {
                ps1.setInt(1, busqueda.getUsuarioId());
                ps1.setString(2, busqueda.getTerminoBusqueda());
                ps1.setInt(3, busqueda.getPuntosGenerados());
                ps1.executeUpdate();
            }

            try (PreparedStatement ps2 = conn.prepareStatement(sqlHistorial)) {
                ps2.setInt(1, busqueda.getUsuarioId());
                ps2.setInt(2, busqueda.getPuntosGenerados());
                ps2.executeUpdate();
            }

            conn.commit();
            return true;
        } catch (SQLException e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ignored) {
                }
            }
            e.printStackTrace();
            return false;
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException ignored) {
                }
            }
        }
    }
}
