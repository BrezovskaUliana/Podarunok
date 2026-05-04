package com.app.sweetgift;

import com.app.sweetgift.config.DatabaseConfig;
import com.app.sweetgift.ui.controller.MainWindowController;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Головна точка входу додатку Sweet Gift.
 * JavaFX десктопний додаток для управління новорічними подарунками
 */
public class SweetGiftApplication extends Application {
    private static final Logger logger = LoggerFactory.getLogger(SweetGiftApplication.class);
    private static final String APP_TITLE = "Sweet Gift Application";
    private static final double INITIAL_WIDTH = 1200.0;
    private static final double INITIAL_HEIGHT = 800.0;
    
    @Override
    public void start(Stage primaryStage) {
        try {
            logger.info("Запуск Sweet Gift Application...");
            
            // Ініціалізація бази даних
            DatabaseConfig.getSessionFactory();
            logger.info("База даних успішно ініціалізована");
            
            // Завантаження головного FXML файлу
            String mainFxmlPath = "/fxml/MainWindow.fxml";
            FXMLLoader loader = new FXMLLoader(getClass().getResource(mainFxmlPath));
            Parent root = loader.load();
            
            // Призначення контролера
            MainWindowController controller = loader.getController();
            // Примітка: initialize() викликається автоматично FXMLLoader після load()
            
            // Створення сцени та сцени
            Scene scene = new Scene(root, INITIAL_WIDTH, INITIAL_HEIGHT);

            // Підключення стилів
            String css = getClass().getResource("/styles/app.css").toExternalForm();
            scene.getStylesheets().add(css);

            primaryStage.setTitle(APP_TITLE);
            primaryStage.setScene(scene);
            primaryStage.setMinWidth(1000.0);
            primaryStage.setMinHeight(700.0);
            
            // Обробник закриття вікна
            primaryStage.setOnCloseRequest(event -> onApplicationClose());
            
            // Відображення вікна
            primaryStage.show();
            logger.info("Sweet Gift Application успішно запущено");
            
        } catch (Exception e) {
            logger.error("Помилка запуску додатку", e);
            System.err.println("Не вдалося запустити додаток: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    @Override
    public void stop() {
        logger.info("Зупинка Sweet Gift Application...");
        onApplicationClose();
    }
    
    private void onApplicationClose() {
        try {
            logger.info("Закриття додатку, звільнення ресурсів...");
            DatabaseConfig.closeSessionFactory();
            logger.info("Додаток успішно закрито");
        } catch (Exception e) {
            logger.error("Помилка очищення ресурсів при закритті", e);
        }
    }
    
    public static void main(String[] args) {
        logger.info("Запуск Sweet Gift Application з аргументами: {}", (Object[]) args);
        launch(args);
    }
}
