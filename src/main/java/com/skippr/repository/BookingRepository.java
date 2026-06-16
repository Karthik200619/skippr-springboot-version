package com.skippr.repository;

import com.skippr.entity.Booking;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.time.LocalDate;
import java.util.List;

@Repository
public interface BookingRepository extends JpaRepository<Booking, Long> {
    List<Booking> findByUserId(Long userId);
    List<Booking> findByServiceIdAndSlotIdAndBookingDate(Long serviceId, Long slotId, LocalDate date);
    
    @Query("SELECT b FROM Booking b WHERE b.service.id = :serviceId AND b.slot.id = :slotId AND b.bookingDate = :date AND b.status = 'PENDING'")
    List<Booking> findPendingByServiceSlotAndDate(Long serviceId, Long slotId, LocalDate date);
}
