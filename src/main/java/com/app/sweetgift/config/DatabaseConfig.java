package com.app.sweetgift.config;

import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;
import com.app.sweetgift.model.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Налаштування Hibernate та ініціалізація SessionFactory
 */
public class DatabaseConfig {
    private static final Logger logger = LoggerFactory.getLogger(DatabaseConfig.class);
    private static SessionFactory sessionFactory;
    
    private DatabaseConfig() {}
    
    /**
     * Ініціалізувати та налаштувати Hibernate SessionFactory
     */
    public static SessionFactory getSessionFactory() {
        if (sessionFactory == null) {
            try {
                String dbUrl = System.getenv().getOrDefault("DB_URL", "jdbc:postgresql://localhost:5432/sweet_gift_db");
                String dbUsername = System.getenv().getOrDefault("DB_USERNAME", "postgres");
                String dbPassword = System.getenv().getOrDefault("DB_PASSWORD", "postgres");

                Configuration config = new Configuration()
                        // Налаштування бази даних
                        .setProperty("hibernate.dialect", "org.hibernate.dialect.PostgreSQLDialect")
                        .setProperty("hibernate.connection.driver_class", "org.postgresql.Driver")
                        .setProperty("hibernate.connection.url", dbUrl)
                        .setProperty("hibernate.connection.username", dbUsername)
                        .setProperty("hibernate.connection.password", dbPassword)
                        
                        // Налаштування пулу з'єднань
                        .setProperty("hibernate.connection.provider_class", "com.zaxxer.hikari.hibernate.HikariConnectionProvider")
                        .setProperty("hibernate.hikari.maximumPoolSize", "10")
                        .setProperty("hibernate.hikari.minimumIdle", "5")
                        .setProperty("hibernate.hikari.connectionTimeout", "10000")
                        .setProperty("hibernate.hikari.idleTimeout", "600000")
                        .setProperty("hibernate.hikari.maxLifetime", "1800000")
                        
                        // Налаштування Hibernate
                        .setProperty("hibernate.hbm2ddl.auto", "validate")
                        .setProperty("hibernate.show_sql", "false")
                        .setProperty("hibernate.format_sql", "true")
                        .setProperty("hibernate.use_sql_comments", "true")
                        .setProperty("hibernate.physical_naming_strategy",
                                "org.hibernate.boot.model.naming.CamelCaseToUnderscoresNamingStrategy")
                        
                        // Пакетна обробка
                        .setProperty("hibernate.jdbc.batch_size", "20")
                        .setProperty("hibernate.jdbc.fetch_size", "50")
                        .setProperty("hibernate.jdbc.batch_versioned_data", "true")
                        
                        // Логування
                        .setProperty("hibernate.generate_statistics", "false")
                        
                        // Додавання класів сутностей
                        .addAnnotatedClass(Sweet.class)
                        .addAnnotatedClass(ChocolateCandy.class)
                        .addAnnotatedClass(HardCandy.class)
                        .addAnnotatedClass(JellyCandy.class)
                        .addAnnotatedClass(NougatCandy.class)
                        .addAnnotatedClass(MarmaladeCandy.class)
                        .addAnnotatedClass(Gift.class);
                
                sessionFactory = config.buildSessionFactory();
                logger.info("Hibernate SessionFactory успішно ініціалізовано");
                
            } catch (Exception e) {
                logger.error("Помилка ініціалізації Hibernate SessionFactory", e);
                throw new ExceptionInInitializerError("SessionFactory initialization failed: " + e.getMessage());
            }
        }
        return sessionFactory;
    }
    
    /**
     * Закрити SessionFactory
     */
    public static void closeSessionFactory() {
        if (sessionFactory != null) {
            try {
                sessionFactory.close();
                logger.info("Hibernate SessionFactory успішно закрито");
            } catch (Exception e) {
                logger.error("Помилка закриття Hibernate SessionFactory", e);
            }
        }
    }
}
