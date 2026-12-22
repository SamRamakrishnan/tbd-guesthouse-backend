package com.shyam.tbdguesthousebackend.dto;

import java.time.LocalDate;
import java.time.LocalTime;

public record RoomTypeResponse(
    Long id,
    String name,
    LocalDate night,
    LocalTime checkInTime,
    int totalRooms,
    int remainingRooms
) {}