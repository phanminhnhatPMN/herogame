package com.herogame.herogame.controller;

import com.herogame.herogame.entity.National;
import com.herogame.herogame.entity.Player;
import com.herogame.herogame.repository.NationalRepository;
import com.herogame.herogame.repository.PlayerRepository;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;

import java.util.List;

public class PlayerController {
    private final PlayerRepository playerRepository = new PlayerRepository();
    private final NationalRepository nationalRepository = new NationalRepository();

    @FXML
    private TextField nameField;

    @FXML
    private TextField scoreField;

    @FXML
    private TextField levelField;

    @FXML
    private ComboBox<National> nationalComboBox;

    @FXML
    private TextField nationalNameField;

    @FXML
    private ComboBox<National> deleteNationalComboBox;

    @FXML
    private TableView<Player> playerTable;

    @FXML
    private TableColumn<Player, Integer> idColumn;

    @FXML
    private TableColumn<Player, String> nameColumn;

    @FXML
    private TableColumn<Player, Integer> scoreColumn;

    @FXML
    private TableColumn<Player, Integer> levelColumn;

    @FXML
    private TableColumn<Player, String> nationalColumn;

    @FXML
    public void initialize() {
        idColumn.setCellValueFactory(new PropertyValueFactory<>("playerId"));
        nameColumn.setCellValueFactory(new PropertyValueFactory<>("playerName"));
        scoreColumn.setCellValueFactory(new PropertyValueFactory<>("highScore"));
        levelColumn.setCellValueFactory(new PropertyValueFactory<>("level"));
        nationalColumn.setCellValueFactory(new PropertyValueFactory<>("nationalName"));
        loadNationalOptions();
        loadAllPlayers();
    }

    @FXML
    private void addPlayer() {
        try {
            National national = getSelectedNational();
            Player player = new Player(
                    0,
                    national.getNationalId(),
                    getRequiredText(nameField, "Name"),
                    parseNumber(scoreField, "Score"),
                    parseNumber(levelField, "Level"),
                    national.getNationalName()
            );

            if (playerRepository.insertPlayer(player)) {
                clearInputs();
                loadAllPlayers();
            }
        } catch (IllegalArgumentException exception) {
            showAlert(Alert.AlertType.WARNING, "Invalid input", exception.getMessage());
        } catch (RuntimeException exception) {
            showAlert(Alert.AlertType.ERROR, "Database error", getErrorMessage(exception));
        }
    }

    @FXML
    private void deletePlayer() {
        try {
            Player selectedPlayer = playerTable.getSelectionModel().getSelectedItem();
            if (selectedPlayer == null) {
                throw new IllegalArgumentException("Please select a player in the table.");
            }

            if (playerRepository.deletePlayer(selectedPlayer.getPlayerId())) {
                loadAllPlayers();
            }
        } catch (IllegalArgumentException exception) {
            showAlert(Alert.AlertType.WARNING, "Delete player", exception.getMessage());
        } catch (RuntimeException exception) {
            showAlert(Alert.AlertType.ERROR, "Database error", getErrorMessage(exception));
        }
    }

    @FXML
    private void searchPlayer() {
        try {
            String keyword = nameField.getText() == null ? "" : nameField.getText().trim();
            if (keyword.isEmpty()) {
                loadAllPlayers();
                return;
            }

            loadPlayers(playerRepository.displayAllByPlayerName(keyword));
        } catch (RuntimeException exception) {
            showAlert(Alert.AlertType.ERROR, "Database error", getErrorMessage(exception));
        }
    }

    @FXML
    private void showTop10() {
        try {
            loadPlayers(playerRepository.displayTop10());
        } catch (RuntimeException exception) {
            showAlert(Alert.AlertType.ERROR, "Database error", getErrorMessage(exception));
        }
    }

    @FXML
    private void showAllPlayers() {
        loadAllPlayers();
    }

    @FXML
    private void addNational() {
        try {
            National national = new National(0, getRequiredText(nationalNameField, "National name"));
            if (nationalRepository.insertNational(national)) {
                nationalNameField.clear();
                loadNationalOptions();
            }
        } catch (IllegalArgumentException exception) {
            showAlert(Alert.AlertType.WARNING, "Invalid input", exception.getMessage());
        } catch (RuntimeException exception) {
            showAlert(Alert.AlertType.ERROR, "Database error", getErrorMessage(exception));
        }
    }

    @FXML
    private void deleteNational() {
        try {
            National national = deleteNationalComboBox.getValue();
            if (national == null) {
                throw new IllegalArgumentException("Please select a national to delete.");
            }

            if (nationalRepository.deleteNational(national.getNationalId())) {
                loadNationalOptions();
                loadAllPlayers();
            }
        } catch (IllegalArgumentException exception) {
            showAlert(Alert.AlertType.WARNING, "Delete national", exception.getMessage());
        } catch (RuntimeException exception) {
            showAlert(Alert.AlertType.ERROR, "Database error", getErrorMessage(exception));
        }
    }

    private void loadAllPlayers() {
        try {
            loadPlayers(playerRepository.displayAll());
        } catch (RuntimeException exception) {
            showAlert(Alert.AlertType.ERROR, "Database error", getErrorMessage(exception));
        }
    }

    private void loadPlayers(List<Player> players) {
        playerTable.getItems().setAll(players);
    }

    private void loadNationalOptions() {
        try {
            List<National> nationals = nationalRepository.getAllNationals();
            nationalComboBox.getItems().setAll(nationals);
            deleteNationalComboBox.getItems().setAll(nationals);

            if (!nationals.isEmpty()) {
                nationalComboBox.getSelectionModel().selectFirst();
                deleteNationalComboBox.getSelectionModel().selectFirst();
            }
        } catch (RuntimeException exception) {
            showAlert(Alert.AlertType.ERROR, "Database error", getErrorMessage(exception));
        }
    }

    private National getSelectedNational() {
        National national = nationalComboBox.getValue();
        if (national == null) {
            throw new IllegalArgumentException("Please add or select a national first.");
        }
        return national;
    }

    private String getRequiredText(TextField field, String fieldName) {
        String value = field.getText() == null ? "" : field.getText().trim();
        if (value.isEmpty()) {
            throw new IllegalArgumentException(fieldName + " cannot be empty.");
        }
        return value;
    }

    private int parseNumber(TextField field, String fieldName) {
        try {
            return Integer.parseInt(getRequiredText(field, fieldName));
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException(fieldName + " must be a valid integer.");
        }
    }

    private void clearInputs() {
        nameField.clear();
        scoreField.clear();
        levelField.clear();
        if (!nationalComboBox.getItems().isEmpty()) {
            nationalComboBox.getSelectionModel().selectFirst();
        }
    }

    private String getErrorMessage(RuntimeException exception) {
        if (exception.getCause() != null && exception.getCause().getMessage() != null) {
            return exception.getCause().getMessage();
        }
        return exception.getMessage();
    }

    private void showAlert(Alert.AlertType alertType, String title, String content) {
        Alert alert = new Alert(alertType);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
}
