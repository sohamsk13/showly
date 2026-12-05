package com.showly.repo;

import com.showly.entity.ShowSeat;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import java.util.List;

public interface ShowSeatRepository extends JpaRepository<ShowSeat, Long> {
    @Query("select ss from ShowSeat ss join fetch ss.seat where ss.showtime.id = :showtimeId order by ss.seat.rowLabel, ss.seat.seatNo")
    List<ShowSeat> findByShowtime(Long showtimeId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select ss from ShowSeat ss join fetch ss.seat where ss.showtime.id = :showtimeId and ss.id in :ids")
    List<ShowSeat> lockByShowtimeAndIds(Long showtimeId, List<Long> ids);

    @Query("select ss from ShowSeat ss where ss.bookingId = :bookingId")
    List<ShowSeat> findByBookingId(Long bookingId);

    @Query("select count(ss) from ShowSeat ss where ss.showtime.id = :showtimeId and ss.status = 'AVAILABLE'")
    long countAvailable(Long showtimeId);

    @Modifying
    @Query("update ShowSeat ss set ss.status = 'AVAILABLE', ss.bookingId = null, ss.holdExpiresAt = null where ss.bookingId = :bookingId")
    int releaseByBooking(Long bookingId);
}
