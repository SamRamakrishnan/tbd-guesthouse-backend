package com.shyam.tbdguesthousebackend.service;

import com.shyam.tbdguesthousebackend.dto.BookingResponse;
import com.shyam.tbdguesthousebackend.dto.CreateBookingRequest;
import com.shyam.tbdguesthousebackend.dto.CreateRoomTypeRequest;
import com.shyam.tbdguesthousebackend.dto.RoomTypeResponse;
import com.shyam.tbdguesthousebackend.entity.Booking;
import com.shyam.tbdguesthousebackend.entity.RoomTypeInventory;
import com.shyam.tbdguesthousebackend.exception.ConflictException;
import com.shyam.tbdguesthousebackend.exception.NotFoundException;
import com.shyam.tbdguesthousebackend.repository.BookingRepository;
import com.shyam.tbdguesthousebackend.repository.RoomTypeInventoryRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@Service
public class RoomBookingService {

    private final RoomTypeInventoryRepository inventoryRepository;
    private final BookingRepository bookingRepository;

    public RoomBookingService(RoomTypeInventoryRepository inventoryRepository,
                              BookingRepository bookingRepository) {
        this.inventoryRepository = inventoryRepository;
        this.bookingRepository = bookingRepository;
    }

    @Transactional
    public RoomTypeResponse createRoomType(CreateRoomTypeRequest request) {
        String normalizedName = request.name().trim();
        inventoryRepository.findByNameIgnoreCaseAndStayDate(normalizedName, request.night())
            .ifPresent(existing -> {
                throw new ConflictException(
                    "Room type '" + normalizedName + "' already exists for night " + request.night()
                );
            });

        try {
            RoomTypeInventory saved = inventoryRepository.saveAndFlush(
                new RoomTypeInventory(
                    normalizedName,
                    request.night(),
                    request.checkInTime(),
                    request.availableRooms()
                )
            );
            return toRoomTypeResponse(saved);
        } catch (DataIntegrityViolationException ex) {
            throw new ConflictException(
                "Room type '" + normalizedName + "' already exists for night " + request.night()
            );
        }
    }

    @Transactional(readOnly = true)
    public RoomTypeResponse getRoomType(String name, LocalDate night) {
        RoomTypeInventory inventory = inventoryRepository
            .findByNameIgnoreCaseAndStayDate(name.trim(), night)
            .orElseThrow(() -> new NotFoundException(
                "Room type '" + name + "' not found for night " + night
            ));
        return toRoomTypeResponse(inventory);
    }

    @Transactional
    public BookingResponse createBooking(CreateBookingRequest request) {
        String normalizedName = request.roomType().trim();

        RoomTypeInventory inventory = inventoryRepository
            .findForUpdate(normalizedName, request.night())
            .orElseThrow(() -> new NotFoundException(
                "Room type '" + normalizedName + "' not found for night " + request.night()
            ));

        if (request.rooms() > inventory.getRemainingRooms()) {
            throw new ConflictException(
                "Requested " + request.rooms() + " room(s), but only " + inventory.getRemainingRooms() + " remain"
            );
        }

        try {
            inventory.deductRooms(request.rooms());
            Booking saved = bookingRepository.save(
                new Booking(
                    inventory,
                    request.rooms(),
                    request.devoteeName().trim(),
                    request.phoneNumber().trim()
                )
            );
            inventoryRepository.flush();
            return toBookingResponse(saved);
        } catch (DataIntegrityViolationException ex) {
            throw new ConflictException("Rooms are no longer available for this night");
        }
    }

    @Transactional(readOnly = true)
    public BookingResponse getBooking(Long bookingId) {
        Booking booking = bookingRepository.findById(bookingId)
            .orElseThrow(() -> new NotFoundException("Booking not found with id " + bookingId));
        return toBookingResponse(booking);
    }

    private RoomTypeResponse toRoomTypeResponse(RoomTypeInventory inv) {
        return new RoomTypeResponse(
            inv.getId(),
            inv.getName(),
            inv.getStayDate(),
            inv.getCheckInTime(),
            inv.getTotalRooms(),
            inv.getRemainingRooms()
        );
    }

    private BookingResponse toBookingResponse(Booking b) {
        return new BookingResponse(
            b.getId(),
            b.getRoomTypeName(),
            b.getStayDate(),
            b.getRoomsBooked(),
            b.getDevoteeName(),
            b.getPhoneNumber(),
            b.getCreatedAt()
        );
    }
}