package com.app.sweetgift;

import org.junit.jupiter.api.*;

import java.lang.reflect.Method;

import static org.assertj.core.api.Assertions.*;

/**
 * Тести не-UI методів життєвого циклу SweetGiftApplication.
 * Повний цикл JavaFX Application start() тут не тестується
 * (потребує первинного Stage) – лише допоміжні методи close/stop.
 */
@DisplayName("SweetGiftApplication – тести допоміжних методів життєвого циклу")
class SweetGiftApplicationTest {

    private SweetGiftApplication app;

    @BeforeEach
    void setUp() {
        app = new SweetGiftApplication();
    }

    @Test
    @DisplayName("stop() – може бути викликано без активної фабрики сесій")
    void testStop() throws Exception {
        // stop() викликає DatabaseConfig.closeSessionFactory(), що є no-op коли null
        assertThatCode(() -> app.stop()).doesNotThrowAnyException();
    }

    @Test
    @DisplayName("onApplicationClose() – без виключення, коли фабрика є null")
    void testOnApplicationClose() throws Exception {
        Method m = SweetGiftApplication.class.getDeclaredMethod("onApplicationClose");
        m.setAccessible(true);
        // Не повинно кидати виключення; лише логує та викликає closeSessionFactory (вже null)
        assertThatCode(() -> m.invoke(app)).doesNotThrowAnyException();
    }
}
