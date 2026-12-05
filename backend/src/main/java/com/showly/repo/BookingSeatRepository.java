package com.showly.repo;

import com.showly.entity.BookingSeat;
import com.showly.entity.BookingSeatId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import java.util.List;

public interface BookingSeatRepository extends JpaRepository<BookingSeat, BookingSeatId> {
    List<BookingSeat> findByIdBookingId(Long bookingId);

    @Modifying
    @Query("delete from BookingSeat bs where bs.id.bookingId = :bookingId")
    int deleteByBookingId(Long bookingId);
}
