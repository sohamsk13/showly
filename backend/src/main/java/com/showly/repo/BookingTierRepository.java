package com.showly.repo;

import com.showly.entity.BookingTier;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface BookingTierRepository extends JpaRepository<BookingTier, Long> {
    List<BookingTier> findByBookingId(Long bookingId);
}
