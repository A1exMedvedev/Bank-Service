package ru.medvedev.lab4.application.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Результат перевода")
public record TransferResponse(

    @Schema(description = "ID трансфера")
    String transferId
) {}
