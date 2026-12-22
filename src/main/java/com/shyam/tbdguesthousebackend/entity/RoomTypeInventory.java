package com.shyam.tbdguesthousebackend.entity;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalTime;

@Entity
@Table(
    name = "room_type_inventory",
    uniqueConstraints = @UniqueConstraint(columnNames = {"name", "stay_date"})
)
public class RoomTypeInventory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name; // e.g., Standard, Deluxe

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

    protected RoomTypeInventory() {}

    public RoomTypeInventory(String name, LocalDate stayDate, LocalTime checkInTime, int totalRooms) {
        this.name = name;
        this.stayDate = stayDate;
        this.checkInTime = checkInTime;
        this.totalRooms = totalRooms;
        this.remainingRooms = totalRooms;
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public LocalDate getStayDate() { return stayDate; }
    public LocalTime getCheckInTime() { return checkInTime; }
    public int getTotalRooms() { return totalRooms; }
    public int getRemainingRooms() { return remainingRooms; }

    public void deductRooms(int count) {
        this.remainingRooms -= count;
    }
}