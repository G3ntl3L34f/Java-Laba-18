package com.example;

import com.example.model.UserRepository;
import com.example.view.MainView;
import com.example.viewmodel.MainViewModel;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class App extends Application {
    @Override
    public void start(Stage stage) throws Exception {
        UserRepository repository = new UserRepository("users.db");
        MainViewModel viewModel = new MainViewModel(repository);

        MainView view = new MainView(stage, viewModel);
        Scene scene = new Scene(view.getRoot(), 650, 430);

        stage.setTitle("JavaFX + SQLite + JSON");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
