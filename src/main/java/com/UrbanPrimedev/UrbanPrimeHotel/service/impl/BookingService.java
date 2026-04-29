package com.UrbanPrimedev.UrbanPrimeHotel.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import com.UrbanPrimedev.UrbanPrimeHotel.dto.BookingDTO;
import com.UrbanPrimedev.UrbanPrimeHotel.dto.Response;
import com.UrbanPrimedev.UrbanPrimeHotel.entity.Booking;
import com.UrbanPrimedev.UrbanPrimeHotel.entity.Room;
import com.UrbanPrimedev.UrbanPrimeHotel.entity.User;
import com.UrbanPrimedev.UrbanPrimeHotel.exception.OurException;
import com.UrbanPrimedev.UrbanPrimeHotel.repo.BookingRepository;
import com.UrbanPrimedev.UrbanPrimeHotel.repo.RoomRepository;
import com.UrbanPrimedev.UrbanPrimeHotel.repo.UserRepository;
import com.UrbanPrimedev.UrbanPrimeHotel.service.EmailService;
import com.UrbanPrimedev.UrbanPrimeHotel.service.PdfInvoiceService;
import com.UrbanPrimedev.UrbanPrimeHotel.service.interfac.IBookingService;
import com.UrbanPrimedev.UrbanPrimeHotel.service.interfac.IRoomService;
import com.UrbanPrimedev.UrbanPrimeHotel.utils.Utils;

import java.time.LocalDate;
import java.util.List;

@Service
public class BookingService implements IBookingService {

    @Autowired
    private BookingRepository bookingRepository;
    @Autowired
    private IRoomService roomService;
    @Autowired
    private RoomRepository roomRepository;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private PdfInvoiceService pdfInvoiceService;

    @Autowired
    private EmailService emailService;


    @Override
    public Response saveBooking(Long roomId, Long userId, Booking bookingRequest) {

        Response response = new Response();

        try {
            if (bookingRequest.getCheckOutDate().isBefore(bookingRequest.getCheckInDate())) {
                throw new IllegalArgumentException("Check in date must come after check out date");
            }
            Room room = roomRepository.findById(roomId).orElseThrow(() -> new OurException("Room Not Found"));
            User user = userRepository.findById(userId).orElseThrow(() -> new OurException("User Not Found"));

            List<Booking> existingBookings = bookingRepository.findByRoomId(roomId);

            if (!roomIsAvailable(bookingRequest, existingBookings)) {
                throw new OurException("Room not Available for selected date range");
            }

            bookingRequest.setRoom(room);
            bookingRequest.setUser(user);
            String bookingConfirmationCode = Utils.generateRandomConfirmationCode(10);
            bookingRequest.setBookingConfirmationCode(bookingConfirmationCode);
            bookingRequest.setRazorpayOrderId(bookingRequest.getRazorpayOrderId());
            bookingRequest.setRazorpayPaymentId(bookingRequest.getRazorpayPaymentId());
            bookingRequest.setPaymentStatus("PAID");
            
            bookingRepository.save(bookingRequest);
            byte[] pdfInvoice = pdfInvoiceService.generateInvoice(
                    user.getName(),
                    room.getRoomType(),
                    bookingRequest.getCheckInDate().toString(),
                    bookingRequest.getCheckOutDate().toString(),
                    bookingConfirmationCode,
                    bookingRequest.getRazorpayPaymentId()
            );

            emailService.sendBookingConfirmationWithInvoice(
                    user.getEmail(),
                    user.getName(),
                    room.getRoomType(),
                    bookingRequest.getCheckInDate().toString(),
                    bookingRequest.getCheckOutDate().toString(),
                    bookingConfirmationCode,
                    pdfInvoice
            );
            response.setStatusCode(200);
            response.setMessage("successful");
            response.setBookingConfirmationCode(bookingConfirmationCode);

        } catch (OurException e) {
            response.setStatusCode(404);
            response.setMessage(e.getMessage());

        } catch (Exception e) {
            response.setStatusCode(500);
            response.setMessage("Error Saving a booking: " + e.getMessage());

        }
        return response;
    }
    public boolean checkRoomAvailability(Long roomId, String checkIn, String checkOut) {

        Room room = roomRepository.findById(roomId)
                .orElseThrow(() -> new OurException("Room Not Found"));

        List<Booking> existingBookings = bookingRepository.findByRoomId(roomId);

        Booking temp = new Booking();
        temp.setCheckInDate(LocalDate.parse(checkIn));
        temp.setCheckOutDate(LocalDate.parse(checkOut));

        return roomIsAvailable(temp, existingBookings);
    }

    @Override
    public Response findBookingByConfirmationCode(String confirmationCode) {

        Response response = new Response();

        try {
            Booking booking = bookingRepository.findByBookingConfirmationCode(confirmationCode).orElseThrow(() -> new OurException("Booking Not Found"));
            BookingDTO bookingDTO = Utils.mapBookingEntityToBookingDTOPlusBookedRooms(booking, true);
            response.setStatusCode(200);
            response.setMessage("successful");
            response.setBooking(bookingDTO);

        } catch (OurException e) {
            response.setStatusCode(404);
            response.setMessage(e.getMessage());

        } catch (Exception e) {
            response.setStatusCode(500);
            response.setMessage("Error Finding a booking: " + e.getMessage());

        }
        return response;
    }

    @Override
    public Response getAllBookings() {

        Response response = new Response();

        try {
            List<Booking> bookingList = bookingRepository.findAll(Sort.by(Sort.Direction.DESC, "id"));
            List<BookingDTO> bookingDTOList = Utils.mapBookingListEntityToBookingListDTO(bookingList);
            response.setStatusCode(200);
            response.setMessage("successful");
            response.setBookingList(bookingDTOList);

        } catch (OurException e) {
            response.setStatusCode(404);
            response.setMessage(e.getMessage());

        } catch (Exception e) {
            response.setStatusCode(500);
            response.setMessage("Error Getting all bookings: " + e.getMessage());

        }
        return response;
    }

    @Override
    public Response cancelBooking(Long bookingId) {

        Response response = new Response();

        try {
            bookingRepository.findById(bookingId).orElseThrow(() -> new OurException("Booking Does Not Exist"));
            bookingRepository.deleteById(bookingId);
            response.setStatusCode(200);
            response.setMessage("successful");

        } catch (OurException e) {
            response.setStatusCode(404);
            response.setMessage(e.getMessage());

        } catch (Exception e) {
            response.setStatusCode(500);
            response.setMessage("Error Cancelling a booking: " + e.getMessage());

        }
        return response;
    }


    private boolean roomIsAvailable(Booking bookingRequest, List<Booking> existingBookings) {

        return existingBookings.stream()
            .noneMatch(existing ->
                bookingRequest.getCheckInDate().isBefore(existing.getCheckOutDate()) &&
                bookingRequest.getCheckOutDate().isAfter(existing.getCheckInDate())
            );
    }
}