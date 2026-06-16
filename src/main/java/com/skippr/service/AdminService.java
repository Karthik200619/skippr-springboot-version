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
public class AdminService {

    private final BlockRepository blockRepository;
    private final FlatRepository flatRepository;
    private final BookingRepository bookingRepository;
    private final UserRepository userRepository;
    private final HelpQueryRepository helpQueryRepository;
    private final ApartmentRepository apartmentRepository;
    private final EmailService emailService;
    private final WhatsAppService whatsAppService;

    // ─── Blocks ────────────────────────────────────────────────────────────────

    @Transactional
    public ApiResponse createBlock(BlockRequest request) {
        Apartment apartment = apartmentRepository.findById(request.getApartmentId())
                .orElseThrow(() -> new RuntimeException("Apartment not found"));

        Block block = Block.builder()
                .name(request.getName())
                .apartment(apartment)
                .build();
        blockRepository.save(block);
        return ApiResponse.success("Block created", BlockDto.from(block));
    }

    public List<BlockDto> getAllBlocks() {
        return blockRepository.findAllByOrderByNameAsc()
                .stream().map(BlockDto::from).collect(Collectors.toList());
    }

    // ─── Flats ─────────────────────────────────────────────────────────────────

    @Transactional
    public ApiResponse createFlat(FlatRequest request) {
        Block block = blockRepository.findById(request.getBlockId())
                .orElseThrow(() -> new RuntimeException("Block not found"));

        Flat flat = Flat.builder()
                .flatNumber(request.getFlatNumber())
                .block(block)
                .build();
        flatRepository.save(flat);
        return ApiResponse.success("Flat created", FlatDto.from(flat));
    }

    public List<FlatDto> getAllFlats() {
        return flatRepository.findAll()
                .stream().map(FlatDto::from).collect(Collectors.toList());
    }

    // ─── Bookings ──────────────────────────────────────────────────────────────

    public List<BookingDto> getAllBookings() {
        return bookingRepository.findAll()
                .stream().map(BookingDto::from).collect(Collectors.toList());
    }

    @Transactional
    public ApiResponse approveBooking(Long bookingId) {
        Booking booking = findBooking(bookingId);
        booking.setStatus(Booking.BookingStatus.APPROVED);
        bookingRepository.save(booking);

        User user = booking.getUser();
        emailService.sendBookingConfirmation(user.getEmail(), user.getName(),
                booking.getService().getName(),
                booking.getSlot().getStartTime() + " - " + booking.getSlot().getEndTime(),
                booking.getBookingDate().toString());

        if (user.getPhone() != null) {
            whatsAppService.sendBookingNotification(user.getPhone(),
                    "Your booking for " + booking.getService().getName() + " on " +
                    booking.getBookingDate() + " has been APPROVED!");
        }

        return ApiResponse.success("Booking approved", BookingDto.from(booking));
    }

    @Transactional
    public ApiResponse rejectBooking(Long bookingId) {
        Booking booking = findBooking(bookingId);
        booking.setStatus(Booking.BookingStatus.REJECTED);
        bookingRepository.save(booking);

        User user = booking.getUser();
        emailService.sendBookingRejection(user.getEmail(), user.getName(), booking.getService().getName());

        return ApiResponse.success("Booking rejected", BookingDto.from(booking));
    }

    @Transactional
    public ApiResponse rejectOtherBookings(Long approvedBookingId) {
        Booking approved = findBooking(approvedBookingId);

        List<Booking> others = bookingRepository
                .findPendingByServiceSlotAndDate(
                        approved.getService().getId(),
                        approved.getSlot().getId(),
                        approved.getBookingDate())
                .stream()
                .filter(b -> !b.getId().equals(approvedBookingId))
                .collect(Collectors.toList());

        others.forEach(b -> {
            b.setStatus(Booking.BookingStatus.REJECTED);
            emailService.sendBookingRejection(b.getUser().getEmail(),
                    b.getUser().getName(), b.getService().getName());
        });
        bookingRepository.saveAll(others);

        return ApiResponse.success("Other bookings for this slot rejected", null);
    }

    // ─── Users ─────────────────────────────────────────────────────────────────

    public List<UserDto> getAllUsers() {
        return userRepository.findAll()
                .stream()
                .filter(u -> u.getRole() == User.Role.CUSTOMER)
                .map(UserDto::from)
                .collect(Collectors.toList());
    }

    @Transactional
    public ApiResponse approveUser(Long userId) {
        User user = findUser(userId);
        user.setStatus(User.UserStatus.APPROVED);
        userRepository.save(user);
        emailService.sendRegistrationApproval(user.getEmail(), user.getName());
        return ApiResponse.success("User approved", UserDto.from(user));
    }

    @Transactional
    public ApiResponse rejectUser(Long userId) {
        User user = findUser(userId);
        user.setStatus(User.UserStatus.REJECTED);
        userRepository.save(user);
        emailService.sendRegistrationRejection(user.getEmail(), user.getName());
        return ApiResponse.success("User rejected", UserDto.from(user));
    }

    @Transactional
    public ApiResponse updateUser(Long userId, UpdateUserRequest request) {
        User user = findUser(userId);
        if (request.getName()  != null) user.setName(request.getName());
        if (request.getPhone() != null) user.setPhone(request.getPhone());
        userRepository.save(user);
        return ApiResponse.success("User updated", UserDto.from(user));
    }

    // ─── Help Queries ──────────────────────────────────────────────────────────

    public List<HelpQueryDto> getAllHelpQueries() {
        return helpQueryRepository.findAll()
                .stream().map(HelpQueryDto::from).collect(Collectors.toList());
    }

    @Transactional
    public ApiResponse resolveHelpQuery(Long queryId, ResolveQueryRequest request) {
        HelpQuery query = helpQueryRepository.findById(queryId)
                .orElseThrow(() -> new RuntimeException("Help query not found"));
        query.setStatus(HelpQuery.QueryStatus.RESOLVED);
        query.setResolution(request.getResolution());
        helpQueryRepository.save(query);
        return ApiResponse.success("Query resolved", HelpQueryDto.from(query));
    }

    // ─── Helpers ───────────────────────────────────────────────────────────────

    private Booking findBooking(Long id) {
        return bookingRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Booking not found: " + id));
    }

    private User findUser(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found: " + id));
    }
}
