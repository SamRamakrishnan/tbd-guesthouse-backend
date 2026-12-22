package com.shyam.tbdguesthousebackend.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import java.time.LocalTime;

public record CreateRoomTypeRequest(
    @NotBlank(message = "Room type name is required")
    String name,

    @NotNull(message = "Night (date) is required")
    LocalDate night,

    @NotNull(message = "Check-in time is required")
    LocalTime checkInTime,

    @Min(value = 1, message = "Available rooms must be at least 1")
    int availableRooms
) {}