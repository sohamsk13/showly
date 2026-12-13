package com.showly.repo;

import com.showly.entity.Showtime;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import java.time.Instant;
import java.util.List;

public interface ShowtimeRepository extends JpaRepository<Showtime, Long> {
    @Query("select s from Showtime s join fetch s.venue v where s.movie.id = :movieId and v.city.id = :cityId and s.startsAt >= :from and s.startsAt < :to order by s.startsAt")
    List<Showtime> findMovieShowtimes(Long movieId, Long cityId, Instant from, Instant to);

    @Query("select s from Showtime s join fetch s.venue v where s.event.id = :eventId and s.startsAt >= :from order by s.startsAt")
    List<Showtime> findEventShowtimes(Long eventId, Instant from);

    @Query("select distinct s.movie.id from Showtime s where s.venue.city.id = :cityId and s.startsAt >= :from")
    List<Long> findMovieIdsInCity(Long cityId, Instant from);

    @Query("select distinct s.event.id from Showtime s where s.venue.city.id = :cityId and s.startsAt >= :from")
    List<Long> findEventIdsInCity(Long cityId, Instant from);

    @Query("select count(s) from Showtime s where s.startsAt >= :from")
    long countStartingAfter(Instant from);

    @Query("select min(s.startsAt) from Showtime s")
    Instant findEarliestStart();

    @Modifying
    @Query(value = "update showtime set starts_at = starts_at + make_interval(secs => :seconds)", nativeQuery = true)
    int shiftAllSeconds(long seconds);
}
