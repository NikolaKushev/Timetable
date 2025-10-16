package com.example.Timetable.service;

import com.example.Timetable.entity.Timeslot;
import com.example.Timetable.repository.TimeslotRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TimeslotService {

    private final TimeslotRepository timeslotRepository;

    public TimeslotService(TimeslotRepository timeslotRepository) {
        this.timeslotRepository = timeslotRepository;
    }

    public List<Timeslot> getAllTimeslots() {
        return timeslotRepository.findAll();
    }
}
