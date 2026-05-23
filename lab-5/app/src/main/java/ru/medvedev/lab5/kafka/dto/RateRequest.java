package ru.medvedev.lab5.kafka.dto;

import jakarta.validation.constraints.Pattern;

public record RateRequest(
    @Pattern(regexp = "^[A-Z]{3}$", message = "Код валюты должен состоять ровно из 3 латинских заглавных букв")
    String currency
) {}
