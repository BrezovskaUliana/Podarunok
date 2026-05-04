package com.app.sweetgift.ui.controller;

import javafx.application.Platform;

import java.lang.reflect.Field;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Ініціалізує безголовий набір інструментів JavaFX (Monocle) один раз для JVM.
 * Усі тести контролерів розширюють цей клас або викликають {@link #ensureJavaFX()}.
 */
public final class JavaFXTestHelper {

    private static volatile boolean started = false;

    private JavaFXTestHelper() {}

    /**
     * Запускає JavaFX Platform із безголовим Monocle, якщо він ще не запущений.
     * Системні властивості для Monocle також встановлюються програмно тут як
     * запасний варіант, якщо виклик не передає їх через argLine surefire.
     */
    public static synchronized void ensureJavaFX() throws Exception {
        if (started) return;
        System.setProperty("java.awt.headless",  "true");
        System.setProperty("testfx.headless",    "true");
        System.setProperty("testfx.robot",       "glass");
        System.setProperty("prism.order",        "sw");
        System.setProperty("prism.text",         "t2k");
        System.setProperty("glass.platform",     "Monocle");
        System.setProperty("monocle.platform",   "Headless");

        CountDownLatch latch = new CountDownLatch(1);
        try {
            Platform.startup(latch::countDown);
        } catch (IllegalStateException e) {
            // Вже запущено (наприклад, інший тестовий клас запустив першим)
            latch.countDown();
        }
        assertTrue(latch.await(60, TimeUnit.SECONDS), "JavaFX Platform did not start in time");
        Platform.setImplicitExit(false);
        started = true;
    }

    /**
     * Виконує {@code action} у потоці JavaFX Application Thread та очікує завершення.
     * Повторно кидає будь-яке виключення, що виникло всередині дії.
     */
    public static void runOnFX(ThrowingRunnable action) throws Exception {
        CountDownLatch latch  = new CountDownLatch(1);
        AtomicReference<Throwable> error = new AtomicReference<>();
        Platform.runLater(() -> {
            try {
                action.run();
            } catch (Throwable t) {
                error.set(t);
            } finally {
                latch.countDown();
            }
        });
        assertTrue(latch.await(120, TimeUnit.SECONDS), "FX runLater timed out");
        if (error.get() != null) {
            throw new RuntimeException(error.get());
        }
    }

    /**
     * Встановлює приватне (можливо успадковане) поле на {@code target} через рефлексію.
     */
    public static void setField(Object target, String name, Object value) throws Exception {
        Class<?> cls = target.getClass();
        while (cls != null) {
            try {
                Field f = cls.getDeclaredField(name);
                f.setAccessible(true);
                f.set(target, value);
                return;
            } catch (NoSuchFieldException e) {
                cls = cls.getSuperclass();
            }
        }
        throw new NoSuchFieldException("Field '" + name + "' not found in class hierarchy of " + target.getClass());
    }

    /**
     * Викликає приватний (можливо успадкований) метод без аргументів на {@code target}.
     */
    public static void invokeMethod(Object target, String name) throws Exception {
        Class<?> cls = target.getClass();
        while (cls != null) {
            try {
                java.lang.reflect.Method m = cls.getDeclaredMethod(name);
                m.setAccessible(true);
                m.invoke(target);
                return;
            } catch (NoSuchMethodException e) {
                cls = cls.getSuperclass();
            }
        }
        throw new NoSuchMethodException("Method '" + name + "' not found in class hierarchy");
    }

    @FunctionalInterface
    public interface ThrowingRunnable {
        void run() throws Exception;
    }
}
