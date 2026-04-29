package com.UrbanPrimedev.UrbanPrimeHotel.service.interfac;

import com.UrbanPrimedev.UrbanPrimeHotel.dto.Response;
import com.UrbanPrimedev.UrbanPrimeHotel.entity.Booking;

public interface IBookingService {

    Response saveBooking(Long roomId, Long userId, Booking bookingRequest);

    Response findBookingByConfirmationCode(String confirmationCode);

    Response getAllBookings();

    Response cancelBooking(Long bookingId);

	boolean checkRoomAvailability(Long roomId, String checkInDate, String checkOutDate);

}