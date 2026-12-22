package com.shyam.tbdguesthousebackend.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.persistence.Version;
import org.hibernate.annotations.Check;

import java.time.LocalDate;
import java.time.LocalTime;

@Entity
@Table(
    name = "room_type_inventory",
    uniqueConstraints = @UniqueConstraint(columnNames = {"name", "stay_date"}),
    indexes = @Index(name = "idx_inventory_name_date", columnList = "name, stay_date")
)
@Check(constraints = "remaining_rooms >= 0 AND remaining_rooms <= total_rooms")
public class RoomTypeInventory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(name = "stay_date", nullable = false)
    private LocalDate stayDate;

    @Column(name = "check_in_time", nullable = false)
    private LocalTime checkInTime;

    @Column(name = "total_rooms", nullable = false)
    private int totalRooms;

    @Column(name = "remaining_rooms", nullable = false)
    private int remainingRooms;

    @Version
    private Long version;

    protected RoomTypeInventory() {
    }

    public RoomTypeInventory(String name, LocalDate stayDate, LocalTime checkInTime, int totalRooms) {
        this.name = name;
        this.stayDate = stayDate;
        this.checkInTime = checkInTime;
        this.totalRooms = totalRooms;
        this.remainingRooms = totalRooms;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public LocalDate getStayDate() {
        return stayDate;
    }

    public LocalTime getCheckInTime() {
        return checkInTime;
    }

    public int getTotalRooms() {
        return totalRooms;
    }

    public int getRemainingRooms() {
        return remainingRooms;
    }

    public Long getVersion() {
        return version;
    }

    public void deductRooms(int count) {
        if (count <= 0) {
            throw new IllegalArgumentException("Room count must be positive");
        }
        if (count > this.remainingRooms) {
            throw new IllegalStateException("Insufficient remaining rooms");
        }
        this.remainingRooms -= count;
    }
}