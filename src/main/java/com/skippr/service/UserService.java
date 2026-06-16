package com.skippr.service;

import com.skippr.dto.*;
import com.skippr.entity.*;
import com.skippr.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final ServiceRepository serviceRepository;
    private final SlotRepository slotRepository;
    private final BookingRepository bookingRepository;
    private final HelpQueryRepository helpQueryRepository;
    private final EmailService emailService;
    private final WhatsAppService whatsAppService;

    public List<ServiceDto> getAllServices() {
        return serviceRepository.findByIsActiveTrue()
                .stream().map(ServiceDto::from).collect(Collectors.toList());
    }

    public List<SlotDto> getSlotsForService(Long serviceId) {
        return slotRepository.findByServiceId(serviceId)
                .stream().map(SlotDto::from).collect(Collectors.toList());
    }

    @Transactional
    public ApiResponse bookService(BookingRequest request, String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));

        com.skippr.entity.Service service = serviceRepository.findById(request.getServiceId())
                .orElseThrow(() -> new RuntimeException("Service not found"));

        Slot slot = slotRepository.findById(request.getSlotId())
                .orElseThrow(() -> new RuntimeException("Slot not found"));

        // Check if slot is already booked (approved) for that date
        long existingApproved = bookingRepository
                .findByServiceIdAndSlotIdAndBookingDate(request.getServiceId(), request.getSlotId(), request.getBookingDate())
                .stream().filter(b -> b.getStatus() == Booking.BookingStatus.APPROVED).count();

        if (existingApproved >= slot.getMaxBookings()) {
            throw new RuntimeException("This slot is fully booked for the selected date");
        }

        Booking booking = Booking.builder()
                .user(user)
                .service(service)
                .slot(slot)
                .bookingDate(request.getBookingDate())
                .notes(request.getNotes())
                .status(Booking.BookingStatus.PENDING)
                .build();

        bookingRepository.save(booking);

        // Async notifications
        emailService.sendBookingConfirmation(user.getEmail(), user.getName(),
                service.getName(), slot.getStartTime() + " - " + slot.getEndTime(),
                request.getBookingDate().toString());

        if (user.getPhone() != null) {
            whatsAppService.sendBookingNotification(user.getPhone(),
                    "Hi " + user.getName() + ", your booking for " + service.getName() +
                    " on " + request.getBookingDate() + " at " + slot.getStartTime() + " is pending approval.");
        }

        return ApiResponse.success("Booking submitted successfully", BookingDto.from(booking));
    }

    public List<BookingDto> getMyBookings(String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));
        return bookingRepository.findByUserId(user.getId())
                .stream().map(BookingDto::from).collect(Collectors.toList());
    }

    @Transactional
    public ApiResponse submitHelpQuery(HelpQueryRequest request, String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));

        HelpQuery query = HelpQuery.builder()
                .user(user)
                .message(request.getMessage())
                .status(HelpQuery.QueryStatus.OPEN)
                .build();

        helpQueryRepository.save(query);
        return ApiResponse.success("Help query submitted", null);
    }
}
