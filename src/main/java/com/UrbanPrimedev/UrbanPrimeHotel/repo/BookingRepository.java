package com.UrbanPrimedev.UrbanPrimeHotel.repo;

import org.springframework.data.jpa.repository.JpaRepository;

import com.UrbanPrimedev.UrbanPrimeHotel.entity.Booking;

import java.util.List;
import java.util.Optional;

public interface BookingRepository extends JpaRepository<Booking, Long> {

    Optional<Booking> findByBookingConfirmationCode(String confirmationCode);

	List<Booking> findByRoomId(Long roomId);

	
}