package com.unpri.charactermanager.view;

import com.unpri.charactermanager.model.Character;
import com.unpri.charactermanager.model.CharacterManager;
import com.unpri.charactermanager.model.CharacterType;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;

public class CharacterController {

    @FXML private TextField nameField;
    @FXML private ComboBox<CharacterType> typeCombo;
    @FXML private TextField levelField;
    @FXML private TextField hpField;
    @FXML private TextField attackField;
    @FXML private TextField searchField;
    @FXML private ComboBox<CharacterType> filterCombo;

    @FXML private TableView<Character> characterTable;
    @FXML private TableColumn<Character, String> nameCol;
    @FXML private TableColumn<Character, CharacterType> typeCol;
    @FXML private TableColumn<Character, Integer> levelCol;
    @FXML private TableColumn<Character, Integer> hpCol;
    @FXML private TableColumn<Character, Integer> attackCol;
    @FXML private TableColumn<Character, Integer> manaCol;

    @FXML private Label statusLabel;
    @FXML private Label totalLabel;
    @FXML private Label averageLabel;
    @FXML private Label strongestLabel;

    private final CharacterManager manager = new CharacterManager();
    private final ObservableList<Character> tableData = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        nameCol.setCellValueFactory(new PropertyValueFactory<>("name"));
        typeCol.setCellValueFactory(new PropertyValueFactory<>("type"));
        levelCol.setCellValueFactory(new PropertyValueFactory<>("level"));
        hpCol.setCellValueFactory(new PropertyValueFactory<>("hitPoints"));
        attackCol.setCellValueFactory(new PropertyValueFactory<>("attack"));
        manaCol.setCellValueFactory(new PropertyValueFactory<>("mana"));

        typeCombo.setItems(FXCollections.observableArrayList(CharacterType.values()));
        filterCombo.setItems(FXCollections.observableArrayList(CharacterType.values()));
        characterTable.setItems(tableData);

        refreshAll();
    }

    @FXML
    private void handleAdd() {
        try {
            String name = nameField.getText() == null ? "" : nameField.getText().trim();
            CharacterType type = typeCombo.getValue();

            if (name.isEmpty()) {
                throw new IllegalArgumentException("Nama karakter tidak boleh kosong.");
            }
            if (type == null) {
                throw new IllegalArgumentException("Role karakter harus dipilih.");
            }
            if (manager.isNameTaken(name)) {
                throw new IllegalArgumentException("Nama '" + name + "' sudah digunakan.");
            }

            int level = parseInt(levelField.getText(), "Level");

            // HP dan attack opsional: kalau kosong, pakai nilai default berdasarkan level
            int hp = hpField.getText().trim().isEmpty()
                    ? level * 100 : parseInt(hpField.getText(), "HP");
            int attack = attackField.getText().trim().isEmpty()
                    ? level * 10 : parseInt(attackField.getText(), "Attack");

            Character character = new Character(name, type, level, hp, attack);

            if (manager.addCharacter(character)) {
                showStatus("Karakter '" + name + "' berhasil ditambahkan.");
                clearForm();
                refreshAll();
            } else {
                showStatus("Gagal menambahkan karakter.");
            }
        } catch (IllegalArgumentException e) {
            showStatus("Error: " + e.getMessage());
        }
    }

    @FXML
    private void handleDelete() {
        Character selected = characterTable.getSelectionModel().getSelectedItem();

        if (selected == null) {
            showStatus("Pilih karakter di tabel terlebih dahulu.");
            return;
        }

        if (manager.removeCharacter(selected.getName())) {
            showStatus("Karakter '" + selected.getName() + "' dihapus.");
            refreshAll();
        }
    }

    @FXML
    private void handleSearch() {
        String keyword = searchField.getText() == null ? "" : searchField.getText().trim();

        if (keyword.isEmpty()) {
            showStatus("Masukkan nama yang dicari.");
            return;
        }

        Character found = manager.findByName(keyword);

        if (found == null) {
            showStatus("Karakter '" + keyword + "' tidak ditemukan.");
        } else {
            tableData.setAll(found);
            characterTable.getSelectionModel().select(found);
            showStatus("Karakter ditemukan: " + found.getName());
        }
    }

    @FXML
    private void handleFilter() {
        CharacterType type = filterCombo.getValue();

        if (type == null) {
            showStatus("Pilih role untuk difilter.");
            return;
        }

        tableData.setAll(manager.findByType(type));
        showStatus("Menampilkan karakter dengan role " + type + ".");
    }

    @FXML
    private void handleShowAll() {
        searchField.clear();
        filterCombo.setValue(null);
        refreshAll();
        showStatus("Menampilkan semua karakter.");
    }

    // ---------- Helper ----------

    private int parseInt(String text, String fieldName) {
        try {
            return Integer.parseInt(text.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(fieldName + " harus berupa angka bulat.");
        }
    }

    private void refreshAll() {
        tableData.setAll(manager.getAllCharacters());

        totalLabel.setText("Total karakter: " + manager.getTotalCharacters());
        averageLabel.setText(String.format("Rata-rata level: %.1f", manager.getAverageLevel()));

        Character strongest = manager.findStrongest();
        strongestLabel.setText("Terkuat: " + (strongest == null
                ? "-" : strongest.getName() + " (ATK " + strongest.getAttack() + ")"));
    }

    private void clearForm() {
        nameField.clear();
        typeCombo.setValue(null);
        levelField.clear();
        hpField.clear();
        attackField.clear();
    }

    private void showStatus(String message) {
        statusLabel.setText(message);
    }
}