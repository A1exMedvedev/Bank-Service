package ru.medvedev.lab2.infrastructure.hibernate;

import org.hibernate.Session;

public class SessionHolder {
    private Session current;

    public Session session() {
        if (current == null) {
            throw new IllegalStateException("Сессия не установлена — репозиторий вызван вне inTransaction().");
        }
        return current;
    }

    public void set(Session session) {
        this.current = session;
    }

    public void clear() {
        this.current = null;
    }
}
