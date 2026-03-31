package com.workday.workday.Controllers;

import com.workday.workday.Models.Attendance;
import com.workday.workday.Models.User;
import com.workday.workday.Repositories.AttendanceRepository;
import com.workday.workday.Repositories.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.*;

@CrossOrigin(origins = "*")
@RestController
@RequestMapping("/progress")
public class ProgressController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private AttendanceRepository attendanceRepository;

    @GetMapping("/monthly")
    public ResponseEntity<?> getMonthlyProgress(@RequestParam String token) {

        // Validate token
        Optional<User> userOpt = userRepository.findByToken(token);
        if (userOpt.isEmpty()) {
            return ResponseEntity.badRequest().body("Invalid or missing token");
        }
        User user = userOpt.get();

        // Current year + month
        LocalDate now = LocalDate.now();
        int year = now.getYear();
        int month = now.getMonthValue();

        // hoursWorked array
        int daysInMonth = YearMonth.of(year, month).lengthOfMonth();
        int[] hoursWorked = new int[daysInMonth];
        Arrays.fill(hoursWorked, 0);

        // Get all logs
        List<Attendance> logs =
                attendanceRepository.findByUserIdAndYearAndMonth(user.getId(), year, month);

        // Track last clock-in
        LocalDateTime lastClockIn = null;
        int currentDayIndex = -1;

        for (Attendance log : logs) {

            String type = log.getEventType().toLowerCase();
            LocalDateTime timestamp = log.getEventDateTime();
            int dayIndex = timestamp.getDayOfMonth() - 1;

            //If we move to a new day and previous day had an unfinished clock in give full hours
            if (currentDayIndex != -1 && dayIndex != currentDayIndex && lastClockIn != null) {
                hoursWorked[currentDayIndex] = 480;
                lastClockIn = null;
            }

            currentDayIndex = dayIndex;

            if (type.equals("clockin")) {
                lastClockIn = timestamp;
            }
            else if (type.equals("clockout")) {

                if (lastClockIn != null) {
                    long minutes = Duration.between(lastClockIn, timestamp).toMinutes();

                    int roundedMinutes = (int) Math.round((double) minutes);

                    hoursWorked[dayIndex] += roundedMinutes;

                    lastClockIn = null;
                } else {
                    hoursWorked[dayIndex] = 480;
                }
            }
        }

        //if last day still has an open clock-in
        if (lastClockIn != null && currentDayIndex != -1) {
            hoursWorked[currentDayIndex] = 480;
        }

        //response
        Map<String, Object> response = new HashMap<>();
        response.put("Year", year);
        response.put("Month", month);
        response.put("HoursWorked", hoursWorked);

        return ResponseEntity.ok(response);
    }
}
