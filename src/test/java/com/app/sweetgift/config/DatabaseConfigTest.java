package com.app.sweetgift.config;

import com.app.sweetgift.model.*;
import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;
import org.junit.jupiter.api.*;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Юніт-тести для DatabaseConfig.
 * Використовує рефлексію для доступу до приватного статичного поля sessionFactory.
 * Кожен тест ін'єктує власну ізольовану SessionFactory, щоб спільна
 * TestSessionFactory репозиторних тестів ніколи не торкалася.
 */
@DisplayName("DatabaseConfig – юніт-тести")
class DatabaseConfigTest {

    private static Field sfField;

    @BeforeAll
    static void setUp() throws Exception {
        sfField = DatabaseConfig.class.getDeclaredField("sessionFactory");
        sfField.setAccessible(true);
    }

    @AfterEach
    void restoreNull() throws Exception {
        sfField.set(null, null);
    }

    /** Створює ізольовану H2 SessionFactory, яку безпечно закривати під час тесту. */
    private SessionFactory buildIsolatedSF() {
        return new Configuration()
                .setProperty("hibernate.dialect", "org.hibernate.dialect.H2Dialect")
                .setProperty("hibernate.connection.driver_class", "org.h2.Driver")
                .setProperty("hibernate.connection.url",
                        "jdbc:h2:mem:configtest_" + System.nanoTime() + ";DB_CLOSE_DELAY=-1")
                .setProperty("hibernate.connection.username", "sa")
                .setProperty("hibernate.connection.password", "")
                .setProperty("hibernate.hbm2ddl.auto", "create-drop")
                .addAnnotatedClass(Sweet.class)
                .addAnnotatedClass(Gift.class)
                .buildSessionFactory();
    }

    @Test
    @DisplayName("closeSessionFactory – no-op, коли sessionFactory є null")
    void testCloseWhenNull() throws Exception {
        sfField.set(null, null);
        assertThatCode(DatabaseConfig::closeSessionFactory).doesNotThrowAnyException();
        // поле досі null (production-код не чіпає його, коли null)
        assertThat(sfField.get(null)).isNull();
    }

    @Test
    @DisplayName("closeSessionFactory – закриває фабрику після ін'єкції")
    void testCloseWithInjectedFactory() throws Exception {
        // Використовуємо ІЗОЛЬОВАНУ SF – ніколи не використовуємо спільну TestSessionFactory
        SessionFactory isolatedSF = buildIsolatedSF();
        assertThat(isolatedSF.isClosed()).isFalse();

        sfField.set(null, isolatedSF);
        DatabaseConfig.closeSessionFactory();

        // Production-код закриває фабрику, але НЕ обнуляє поле
        assertThat(isolatedSF.isClosed()).isTrue();
    }

    @Test
    @DisplayName("closeSessionFactory – допускає вже закриту фабрику")
    void testCloseAlreadyClosed() throws Exception {
        SessionFactory isolatedSF = buildIsolatedSF();
        isolatedSF.close(); // попередньо закриваємо
        sfField.set(null, isolatedSF);

        // Не повинно кидати виключення, навіть якщо фабрика вже закрита
        assertThatCode(DatabaseConfig::closeSessionFactory).doesNotThrowAnyException();
    }

    @Test
    @DisplayName("closeSessionFactory – блок catch спрацьовує, коли close() кидає виключення")
    void testCloseSessionFactoryThrows() throws Exception {
        SessionFactory brokenSF = mock(SessionFactory.class);
        doThrow(new RuntimeException("close error")).when(brokenSF).close();
        sfField.set(null, brokenSF);
        // Повинно поглинути виключення (спрацьовує блок catch рядки 83-84)
        assertThatCode(DatabaseConfig::closeSessionFactory).doesNotThrowAnyException();
    }
}
