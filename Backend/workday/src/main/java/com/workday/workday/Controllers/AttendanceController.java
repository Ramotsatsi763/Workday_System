package com.workday.workday.Controllers;

import com.workday.workday.Models.Attendance;
import com.workday.workday.Models.SuccessfulAttendance;
import com.workday.workday.Models.User;
import com.workday.workday.Repositories.AttendanceRepository;
import com.workday.workday.Repositories.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.Optional;

@CrossOrigin(origins = "*")
@RestController
@RequestMapping("/attendance")
public class AttendanceController {

    @Autowired
    private AttendanceRepository attendanceRepository;

    @Autowired
    private UserRepository userRepository;

    @PostMapping(path = "/logEvent", produces = "application/json")
    public ResponseEntity<?> logEvent(@RequestParam String token, @RequestParam String eventType) {
        //Validate token and find user
        Optional<User> userOpt = userRepository.findByToken(token);
        if (userOpt.isEmpty()) {
            return ResponseEntity.badRequest().body("Invalid or missing token");
        }

        User user = userOpt.get();

        //Validate event type
        if (!eventType.equalsIgnoreCase("clockin") && !eventType.equalsIgnoreCase("clockout")) {
            return ResponseEntity.badRequest().body("Invalid event type. Must be 'clockin' or 'clockout'");
        }

        //Create attendance record
        Attendance attendance = new Attendance();
        attendance.setUser(user);
        attendance.setEventType(eventType.toLowerCase());
        attendance.setEventDateTime(LocalDateTime.now());

        //Save to DB
        attendanceRepository.save(attendance);

        //Align everything
        SuccessfulAttendance successfulattendance = new SuccessfulAttendance();
        successfulattendance.setMessage("Event logged successfully for user: " + user.getName());
        successfulattendance.setStatus(0);
        successfulattendance.setEvent_type("clockin");

        return ResponseEntity.ok(successfulattendance);
    }

     @GetMapping(path = "/last", produces = "application/json")
    public ResponseEntity<?> getLastEvent(@RequestParam String token) {

        Optional<User> userOpt = userRepository.findByToken(token);
        if (userOpt.isEmpty()) {
            return ResponseEntity.badRequest().body("Invalid token");
        }

        User user = userOpt.get();

        Attendance last = attendanceRepository.findTopByUserIdOrderByEventDateTimeDesc(user.getId());

        return ResponseEntity.ok(last);
    }
}
