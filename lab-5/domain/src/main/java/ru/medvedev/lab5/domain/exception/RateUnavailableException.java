package ru.medvedev.lab5.domain.exception;

public class RateUnavailableException extends RuntimeException {
    public RateUnavailableException(String message) {
        super(message);
    }
}
