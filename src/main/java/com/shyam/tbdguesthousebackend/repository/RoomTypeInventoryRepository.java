package com.shyam.tbdguesthousebackend.repository;

import com.shyam.tbdguesthousebackend.entity.RoomTypeInventory;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDate;
import java.util.Optional;

public interface RoomTypeInventoryRepository extends JpaRepository<RoomTypeInventory, Long> {
    Optional<RoomTypeInventory> findByNameIgnoreCaseAndStayDate(String name, LocalDate stayDate);
}