package com.shyam.tbdguesthousebackend.repository;



import com.shyam.tbdguesthousebackend.entity.RoomTypeInventory;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.Optional;

public interface RoomTypeInventoryRepository extends JpaRepository<RoomTypeInventory, Long> {

    Optional<RoomTypeInventory> findByNameIgnoreCaseAndStayDate(String name, LocalDate stayDate);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        SELECT r FROM RoomTypeInventory r
        WHERE LOWER(r.name) = LOWER(:name)
          AND r.stayDate = :stayDate
        """)
    Optional<RoomTypeInventory> findForUpdate(
            @Param("name") String name,
            @Param("stayDate") LocalDate stayDate
    );
}