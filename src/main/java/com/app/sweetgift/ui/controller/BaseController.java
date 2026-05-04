package com.app.sweetgift.ui.controller;

import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.ButtonType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Optional;

/**
 * Базовий контролер для всіх JavaFX контролерів.
 * Надає спільні методи для відображення діалогів та обробки помилок.
 */
public abstract class BaseController {

    protected static final Logger logger = LoggerFactory.getLogger(BaseController.class);

    /**
     * Ініціалізувати контролер.
     * Викликається автоматично після завантаження FXML.
     */
    public abstract void initialize();

    /**
     * Оновити елементи інтерфейсу.
     */
    public abstract void refreshView();

    /**
     * Обробити виняток: записати у лог і показати діалог помилки.
     *
     * @param e       перехоплений виняток
     * @param message повідомлення для користувача
     */
    protected void handleError(Exception e, String message) {
        logger.error("{}: {}", message, e.getMessage(), e);
        showErrorDialog("Помилка", message + ":\n" + e.getMessage());
    }

    /**
     * Показати діалог помилки (AlertType.ERROR).
     *
     * @param title   заголовок діалогу
     * @param message текст повідомлення
     */
    protected void showErrorDialog(String title, String message) {
        logger.warn("Діалог помилки: {} — {}", title, message);
        Alert alert = new Alert(AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    /**
     * Показати інформаційний діалог (AlertType.INFORMATION).
     *
     * @param title   заголовок діалогу
     * @param message текст повідомлення
     */
    protected void showInfoDialog(String title, String message) {
        logger.info("Інформаційний діалог: {} — {}", title, message);
        Alert alert = new Alert(AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    /**
     * Показати діалог підтвердження (AlertType.CONFIRMATION).
     *
     * @param title   заголовок діалогу
     * @param message текст запитання
     * @return true, якщо користувач підтвердив дію
     */
    protected boolean showConfirmDialog(String title, String message) {
        Alert alert = new Alert(AlertType.CONFIRMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        Optional<ButtonType> result = alert.showAndWait();
        return result.isPresent() && result.get() == ButtonType.OK;
    }
}

