package ru.medvedev.lab1.application.application.mapper;

public final class EnumMapper {
    private EnumMapper() {
    }

    public static <E extends Enum<E>> E parse(Class<E> enumClass, String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        try {
            return Enum.valueOf(enumClass, value.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Недопустимое значение '" + value + "' для " + enumClass.getSimpleName());
        }
    }
}
