package com.shyam.tbdguesthousebackend.repository;

import com.shyam.tbdguesthousebackend.entity.Booking;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BookingRepository extends JpaRepository<Booking, Long> {
}