package com.shyam.tbdguesthousebackend.controller;

import com.shyam.tbdguesthousebackend.dto.BookingResponse;
import com.shyam.tbdguesthousebackend.dto.CreateBookingRequest;
import com.shyam.tbdguesthousebackend.service.RoomBookingService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/bookings")
public class BookingController {

    private final RoomBookingService service;

    public BookingController(RoomBookingService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<BookingResponse> createBooking(@Valid @RequestBody CreateBookingRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.createBooking(request));
    }

    @GetMapping("/{id}")
    public ResponseEntity<BookingResponse> getBooking(@PathVariable Long id) {
        return ResponseEntity.ok(service.getBooking(id));
    }
}