package com.shyam.tbdguesthousebackend.entity;

import jakarta.persistence.*;
import java.time.Instant;
import java.time.LocalDate;

@Entity
@Table(name = "bookings")
public class Booking {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "room_type_inventory_id", nullable = false)
    private RoomTypeInventory roomTypeInventory;

    @Column(name = "room_type_name", nullable = false)
    private String roomTypeName;

    @Column(name = "stay_date", nullable = false)
    private LocalDate stayDate;

    @Column(name = "rooms_booked", nullable = false)
    private int roomsBooked;

    @Column(name = "devotee_name", nullable = false)
    private String devoteeName;

    @Column(name = "phone_number", nullable = false)
    private String phoneNumber;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    protected Booking() {}

    public Booking(RoomTypeInventory inventory, int roomsBooked, String devoteeName, String phoneNumber) {
        this.roomTypeInventory = inventory;
        this.roomTypeName = inventory.getName();
        this.stayDate = inventory.getStayDate();
        this.roomsBooked = roomsBooked;
        this.devoteeName = devoteeName;
        this.phoneNumber = phoneNumber;
        this.createdAt = Instant.now();
    }

    public Long getId() { return id; }
    public String getRoomTypeName() { return roomTypeName; }
    public LocalDate getStayDate() { return stayDate; }
    public int getRoomsBooked() { return roomsBooked; }
    public String getDevoteeName() { return devoteeName; }
    public String getPhoneNumber() { return phoneNumber; }
    public Instant getCreatedAt() { return createdAt; }
}