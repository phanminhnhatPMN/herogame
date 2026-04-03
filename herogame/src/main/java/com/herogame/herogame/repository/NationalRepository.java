package com.herogame.herogame.repository;

import com.herogame.herogame.config.DBConnection;
import com.herogame.herogame.entity.National;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class NationalRepository {
    public boolean insertNational(National national) {
        String sql = "INSERT INTO National (NationalName) VALUES (?)";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, national.getNationalName());
            return statement.executeUpdate() > 0;
        } catch (SQLException exception) {
            throw new RuntimeException("Cannot insert national into HeroGame database.", exception);
        }
    }

    public boolean deleteNational(int nationalId) {
        String sql = "DELETE FROM National WHERE NationalId = ?";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, nationalId);
            return statement.executeUpdate() > 0;
        } catch (SQLException exception) {
            throw new RuntimeException("Cannot delete national from HeroGame database.", exception);
        }
    }

    public List<National> getAllNationals() {
        String sql = "SELECT NationalId, NationalName FROM National ORDER BY NationalName";
        List<National> nationals = new ArrayList<>();

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                nationals.add(new National(
                        resultSet.getInt("NationalId"),
                        resultSet.getString("NationalName")
                ));
            }
        } catch (SQLException exception) {
            throw new RuntimeException("Cannot read nationals from HeroGame database.", exception);
        }

        return nationals;
    }
}
