package com.example.view;

import com.example.model.User;
import com.example.viewmodel.MainViewModel;
import javafx.collections.FXCollections;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;
import java.nio.file.Path;
import java.util.List;

public class MainView {
    private final Stage stage;
    private final MainViewModel viewModel;
    private final VBox root = new VBox(10);
    private final ListView<User> userList = new ListView<>();

    public MainView(Stage stage, MainViewModel viewModel) {
        this.stage = stage;
        this.viewModel = viewModel;
        createInterface();
        refreshList();
    }

    public Parent getRoot() {
        return root;
    }

    private void createInterface() {
        root.setStyle("-fx-padding: 15;");

        Label title = new Label("Список пользователей");
        title.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        TextField nameField = new TextField();
        nameField.setPromptText("Имя");
        TextField emailField = new TextField();
        emailField.setPromptText("Email");

        Button addButton = new Button("Добавить");
        addButton.setOnAction(event -> {
            try {
                String message = viewModel.addUser(nameField.getText(), emailField.getText());
                nameField.clear();
                emailField.clear();
                refreshList();
                showInfo(message);
            } catch (Exception e) {
                showError(e.getMessage());
            }
        });

        HBox addPanel = new HBox(8, nameField, emailField, addButton);

        Button importButton = new Button("Импортировать из JSON");
        importButton.setOnAction(event -> importFile());

        Button exportButton = new Button("Экспортировать в JSON");
        exportButton.setOnAction(event -> exportFile());

        HBox filePanel = new HBox(8, importButton, exportButton);

        root.getChildren().addAll(title, userList, addPanel, filePanel);
        VBox.setVgrow(userList, Priority.ALWAYS);
    }

    private void importFile() {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Выберите JSON-файл");
        chooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("JSON файлы", "*.json")
        );

        File file = chooser.showOpenDialog(stage);
        if (file == null) {
            return;
        }

        try {
            String report = viewModel.importUsers(file.toPath());
            refreshList();
            showInfo(report);
        } catch (Exception e) {
            showError(e.getMessage());
        }
    }

    private void exportFile() {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Сохранить JSON-файл");
        chooser.setInitialFileName("export.json");
        chooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("JSON файлы", "*.json")
        );

        File file = chooser.showSaveDialog(stage);
        if (file == null) {
            return;
        }

        Path path = file.toPath();
        if (file.exists()) {
            Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
            confirmation.setTitle("Подтверждение");
            confirmation.setHeaderText("Файл уже существует");
            confirmation.setContentText("Заменить существующий файл?");
            if (confirmation.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) {
                return;
            }
        }

        try {
            viewModel.exportUsers(path);
            showInfo("Данные экспортированы в " + file.getName());
        } catch (Exception e) {
            showError(e.getMessage());
        }
    }

    private void refreshList() {
        try {
            List<User> users = viewModel.getUsers();
            userList.setItems(FXCollections.observableArrayList(users));
        } catch (Exception e) {
            showError("Не удалось загрузить список: " + e.getMessage());
        }
    }

    private void showInfo(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Результат");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Ошибка");
        alert.setHeaderText(null);
        alert.setContentText(message == null ? "Неизвестная ошибка" : message);
        alert.showAndWait();
    }
}
