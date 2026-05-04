package com.app.sweetgift;

import com.app.sweetgift.model.*;
import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;

/**
 * Спільна H2 in-memory SessionFactory для репозиторних/інтеграційних тестів.
 * Таблиці створюються при першому збиранні та видаляються при виході з JVM.
 * Якщо тест випадково закриє фабрику, наступний виклик перестворить її.
 */
public final class TestSessionFactory {

    private static volatile SessionFactory instance;

    private TestSessionFactory() {}

    public static synchronized SessionFactory get() {
        if (instance == null || !instance.isOpen()) {
            instance = build();
        }
        return instance;
    }

    private static SessionFactory build() {
        SessionFactory sf = new Configuration()
                .setProperty("hibernate.dialect",
                        "org.hibernate.dialect.H2Dialect")
                .setProperty("hibernate.connection.driver_class",
                        "org.h2.Driver")
                .setProperty("hibernate.connection.url",
                        "jdbc:h2:mem:testdb;DB_CLOSE_DELAY=-1;MODE=PostgreSQL;NON_KEYWORDS=VALUE")
                .setProperty("hibernate.connection.username", "sa")
                .setProperty("hibernate.connection.password", "")
                .setProperty("hibernate.hbm2ddl.auto", "create-drop")
                .setProperty("hibernate.show_sql", "false")
                .setProperty("hibernate.physical_naming_strategy",
                        "org.hibernate.boot.model.naming.CamelCaseToUnderscoresNamingStrategy")
                .setProperty("hibernate.discriminator.ignore_explicit_for_joined", "true")
                .addAnnotatedClass(Sweet.class)
                .addAnnotatedClass(ChocolateCandy.class)
                .addAnnotatedClass(HardCandy.class)
                .addAnnotatedClass(JellyCandy.class)
                .addAnnotatedClass(NougatCandy.class)
                .addAnnotatedClass(MarmaladeCandy.class)
                .addAnnotatedClass(Gift.class)
                .buildSessionFactory();

        // Hibernate JOINED-inheritance ігнорує @DiscriminatorColumn і ніколи
        // не вставляє значення для candy_type, але згенерований DDL позначає його NOT NULL.
        // Послаблюємо обмеження, щоб H2 приймав вставки (відповідає prod-схемі,
        // яка була створена Flyway без цього NOT NULL).
        try (org.hibernate.Session s = sf.openSession()) {
            s.doWork(conn -> {
                try (java.sql.Statement st = conn.createStatement()) {
                    st.execute("ALTER TABLE sweet ALTER COLUMN candy_type VARCHAR(50) NULL");
                }
            });
        } catch (Exception ignored) {
            // стовпець вже може бути nullable у майбутніх версіях Hibernate
        }
        return sf;
    }
}

