package com.herogame.herogame.repository;

import com.herogame.herogame.config.DBConnection;
import com.herogame.herogame.entity.Player;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class PlayerRepository {
    public boolean insertPlayer(Player player) {
        String sql = "INSERT INTO Player (NationalId, PlayerName, HighScore, `Level`) VALUES (?, ?, ?, ?)";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, player.getNationalId());
            statement.setString(2, player.getPlayerName());
            statement.setInt(3, player.getHighScore());
            statement.setInt(4, player.getLevel());
            return statement.executeUpdate() > 0;
        } catch (SQLException exception) {
            throw new RuntimeException("Cannot insert player into HeroGame database.", exception);
        }
    }

    public boolean deletePlayer(int playerId) {
        String sql = "DELETE FROM Player WHERE PlayerId = ?";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, playerId);
            return statement.executeUpdate() > 0;
        } catch (SQLException exception) {
            throw new RuntimeException("Cannot delete player from HeroGame database.", exception);
        }
    }

    public List<Player> displayAll() {
        String sql = baseSelectSql() + " ORDER BY p.PlayerId";
        return fetchPlayers(sql, null);
    }

    public List<Player> displayAllByPlayerName(String name) {
        String sql = baseSelectSql() + " WHERE p.PlayerName LIKE ? ORDER BY p.PlayerName";
        return fetchPlayers(sql, statement -> statement.setString(1, "%" + name + "%"));
    }

    public List<Player> displayTop10() {
        String sql = baseSelectSql() + " ORDER BY p.HighScore DESC, p.PlayerId ASC LIMIT 10";
        return fetchPlayers(sql, null);
    }

    private String baseSelectSql() {
        return "SELECT p.PlayerId, p.NationalId, p.PlayerName, p.HighScore, p.`Level` AS Level, "
                + "COALESCE(n.NationalName, '') AS NationalName "
                + "FROM Player p LEFT JOIN National n ON p.NationalId = n.NationalId";
    }

    private List<Player> fetchPlayers(String sql, StatementConfigurer statementConfigurer) {
        List<Player> players = new ArrayList<>();

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            if (statementConfigurer != null) {
                statementConfigurer.configure(statement);
            }

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    players.add(mapPlayer(resultSet));
                }
            }
        } catch (SQLException exception) {
            throw new RuntimeException("Cannot read players from HeroGame database.", exception);
        }

        return players;
    }

    private Player mapPlayer(ResultSet resultSet) throws SQLException {
        return new Player(
                resultSet.getInt("PlayerId"),
                (Integer) resultSet.getObject("NationalId"),
                resultSet.getString("PlayerName"),
                resultSet.getInt("HighScore"),
                resultSet.getInt("Level"),
                resultSet.getString("NationalName")
        );
    }

    @FunctionalInterface
    private interface StatementConfigurer {
        void configure(PreparedStatement statement) throws SQLException;
    }
}
