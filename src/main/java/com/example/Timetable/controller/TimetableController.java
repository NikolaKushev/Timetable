package com.example.Timetable.controller;

import com.example.Timetable.entity.Timetable;
import com.example.Timetable.service.TimetableService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class TimetableController {

    private final TimetableService timetableService;

    public TimetableController(TimetableService timetableService) {
        this.timetableService = timetableService;
    }

    // REST endpoint за цялото разписание
    @GetMapping("/timetable")
    public ResponseEntity<List<Timetable>> generateTimetable() {
        List<Timetable> result = timetableService.generateFullSchedule();
        return ResponseEntity.ok(result);
    }
}
