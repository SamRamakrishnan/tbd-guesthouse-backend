package com.shyam.tbdguesthousebackend.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import java.time.LocalDate;

public record CreateBookingRequest(
    @NotBlank(message = "Room type name is required")
    String roomType,

    @NotNull(message = "Night (date) is required")
    LocalDate night,

    @Min(value = 1, message = "Must book at least 1 room")
    int rooms,

    @NotBlank(message = "Devotee name is required")
    String devoteeName,

    @NotBlank(message = "Phone number is required")
    @Pattern(regexp = "^[0-9+\\-\\s]{7,15}$", message = "Invalid phone number format")
    String phoneNumber
) {}