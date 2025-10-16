package com.example.Timetable.controller;

import com.example.Timetable.entity.Timeslot;
import com.example.Timetable.service.TimeslotService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/timeslots")
public class TimeslotController {

    private final TimeslotService timeslotService;

    public TimeslotController(TimeslotService timeslotService) {
        this.timeslotService = timeslotService;
    }

    @GetMapping
    public ResponseEntity<List<Timeslot>> getAllTimeslots() {
        return ResponseEntity.ok(timeslotService.getAllTimeslots());
    }
}
