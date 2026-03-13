package com.bibliotheque.gestion_clinique.vue;

import com.bibliotheque.gestion_clinique.util.DataInitializer;
import com.bibliotheque.gestion_clinique.util.JPAUtil;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class MainApp extends Application {

    @Override
    public void start(Stage stage) throws Exception {

        // Initialiser la base de données
        DataInitializer.initialiser();

        FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/com/bibliotheque/gestion_clinique/fxml/login.fxml")
        );

        Scene scene = new Scene(loader.load(), 600, 400);
        stage.setTitle("Gestion Clinique Médicale");
        stage.setScene(scene);
        stage.setResizable(false);
        stage.show();
    }

    @Override
    public void stop() {
        // Fermer la connexion JPA proprement
        JPAUtil.close();
    }

    public static void main(String[] args) {
        launch(args);
    }
}