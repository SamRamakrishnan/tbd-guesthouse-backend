package com.shyam.tbdguesthousebackend.controller;

import com.shyam.tbdguesthousebackend.dto.*;
import com.shyam.tbdguesthousebackend.service.RoomBookingService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/v1/room-types")
public class RoomTypeController {

    private final RoomBookingService service;

    public RoomTypeController(RoomBookingService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<RoomTypeResponse> createRoomType(@Valid @RequestBody CreateRoomTypeRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.createRoomType(request));
    }

    @GetMapping("/{name}")
    public ResponseEntity<RoomTypeResponse> getRoomType(
        @PathVariable String name,
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate night
    ) {
        return ResponseEntity.ok(service.getRoomType(name, night));
    }
}