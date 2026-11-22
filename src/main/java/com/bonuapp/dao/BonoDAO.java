package com.bonuapp.dao;

import com.bonuapp.util.DatabaseConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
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
            ps.setBigDecimal(5, java.math.BigDecimal.valueOf(monto));

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}
