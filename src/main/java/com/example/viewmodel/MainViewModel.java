package com.example.viewmodel;

import com.example.model.User;
import com.example.model.UserRepository;
import com.google.gson.Gson;
import com.google.gson.JsonParseException;
import com.google.gson.reflect.TypeToken;

import java.io.IOException;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class MainViewModel {
    private final UserRepository repository;
    private final Gson gson = new Gson();

    public MainViewModel(UserRepository repository) {
        this.repository = repository;
    }

    public List<User> getUsers() throws SQLException {
        return repository.getUsers();
    }

    public String addUser(String name, String email) throws Exception {
        User user = validate(name, email);
        if (repository.emailExists(user.getEmail())) {
            throw new IllegalArgumentException("Пользователь с таким email уже существует.");
        }
        repository.addUser(user);
        return "Пользователь добавлен.";
    }

    public String importUsers(Path file) throws Exception {
        String json = Files.readString(file, StandardCharsets.UTF_8);
        Type listType = new TypeToken<List<User>>() {}.getType();
        List<User> imported;

        try {
            imported = gson.fromJson(json, listType);
        } catch (JsonParseException e) {
            throw new IllegalArgumentException("Некорректный JSON-файл.");
        }

        if (imported == null) {
            throw new IllegalArgumentException("JSON должен содержать массив пользователей.");
        }

        List<User> validUsers = new ArrayList<>();
        int rejected = 0;
        List<String> reasons = new ArrayList<>();

        // Сначала проверяем весь файл. До окончания проверки база не изменяется.
        for (int i = 0; i < imported.size(); i++) {
            try {
                User user = validate(imported.get(i).getName(), imported.get(i).getEmail());
                boolean duplicateInFile = validUsers.stream()
                        .anyMatch(existing -> existing.getEmail().equalsIgnoreCase(user.getEmail()));
                if (duplicateInFile || repository.emailExists(user.getEmail())) {
                    rejected++;
                    reasons.add("строка " + (i + 1) + ": повтор email");
                } else {
                    validUsers.add(user);
                }
            } catch (Exception e) {
                rejected++;
                reasons.add("строка " + (i + 1) + ": " + e.getMessage());
            }
        }

        try {
            repository.addUsersTransaction(validUsers);
        } catch (SQLException e) {
            throw new SQLException("Ошибка базы данных. Импорт отменён, изменения откатаны.", e);
        }

        int added = validUsers.size();
        StringBuilder report = new StringBuilder("Импорт завершён. Добавлено: ")
                .append(added).append(", отклонено: ").append(rejected).append(".");
        if (!reasons.isEmpty()) {
            report.append("\nПричины:\n").append(String.join("\n", reasons));
        }
        return report.toString();
    }

    public void exportUsers(Path file) throws Exception {
        List<User> users = repository.getUsers();
        String json = gson.toJson(users);
        Files.writeString(file, json, StandardCharsets.UTF_8);
    }

    private User validate(String name, String email) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("имя не должно быть пустым");
        }
        if (email == null || email.trim().isEmpty()) {
            throw new IllegalArgumentException("email не должен быть пустым");
        }
        return new User(0, name.trim(), email.trim());
    }
}
