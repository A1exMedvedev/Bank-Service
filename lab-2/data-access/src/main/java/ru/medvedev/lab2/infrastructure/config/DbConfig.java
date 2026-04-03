package ru.medvedev.lab2.infrastructure.config;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class DbConfig {
    private final Properties resolved;

    private DbConfig(Properties resolved) {
        this.resolved = resolved;
    }

    public static DbConfig loadFromResource(String resourcePath) {
        Properties props = new Properties();
        try (InputStream in = DbConfig.class.getClassLoader().getResourceAsStream(resourcePath)) {
            if (in == null) {
                throw new IllegalStateException("Не найден resources файл: " + resourcePath);
            }
            props.load(in);
        } catch (IOException e) {
            throw new IllegalStateException("Не удалось прочитать resources файл: " + resourcePath, e);
        }
        Properties overridden = new Properties();
        for (String name : props.stringPropertyNames()) {
            String sys = System.getProperty(name);
            overridden.setProperty(name, sys != null ? sys : props.getProperty(name));
        }
        return new DbConfig(overridden);
    }

    public String jdbcUrl() {
        return resolved.getProperty("db.url");
    }

    public String username() {
        return resolved.getProperty("db.username");
    }

    public String password() {
        return resolved.getProperty("db.password");
    }

    public Properties hibernateSettings() {
        Properties settings = new Properties();
        settings.setProperty("hibernate.connection.url", jdbcUrl());
        settings.setProperty("hibernate.connection.username", username());
        settings.setProperty("hibernate.connection.password", password());
        settings.setProperty("hibernate.dialect", resolved.getProperty("hibernate.dialect"));
        settings.setProperty("hibernate.hbm2ddl.auto", resolved.getProperty("hibernate.hbm2ddl.auto"));
        settings.setProperty("hibernate.show_sql", resolved.getProperty("hibernate.show_sql", "false"));
        settings.setProperty("hibernate.format_sql", resolved.getProperty("hibernate.format_sql", "false"));
        settings.setProperty("hibernate.jdbc.lob.non_contextual_creation", "true");
        settings.setProperty("hibernate.enable_lazy_load_no_trans", "false");
        return settings;
    }
}
