package com.shyam.tbdguesthousebackend.dto;

import java.time.Instant;
import java.time.LocalDate;

public record BookingResponse(
    Long bookingId,
    String roomType,
    LocalDate night,
    int roomsBooked,
    String devoteeName,
    String phoneNumber,
    Instant createdAt
) {}