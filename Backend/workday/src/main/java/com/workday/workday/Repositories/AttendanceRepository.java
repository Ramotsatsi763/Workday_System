package com.workday.workday.Repositories;

import com.workday.workday.Models.Attendance;
import com.workday.workday.Models.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface AttendanceRepository extends JpaRepository<Attendance, Long> {

    // Find all attendance records for a specific user
    List<Attendance> findByUser(User user);

    // Find attendance between two LocalDateTime instances
    List<Attendance> findByUserIdAndEventDateTimeBetween(
            Long userId,
            LocalDateTime start,
            LocalDateTime end
    );

    // find attendance by year and month
   @Query("SELECT a FROM Attendance a " +
           "WHERE a.user.id = :userId " +
           "AND YEAR(a.eventDateTime) = :year " +
           "AND MONTH(a.eventDateTime) = :month " +
           "ORDER BY a.eventDateTime ASC")
    List<Attendance> findByUserIdAndYearAndMonth(
            @Param("userId") Long userId,
            @Param("year") int year,
            @Param("month") int month
    );
     Attendance findTopByUserIdOrderByEventDateTimeDesc(Long userId);
}
