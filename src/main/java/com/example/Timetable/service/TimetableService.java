package com.example.Timetable.service;

import com.example.Timetable.entity.*;
import com.example.Timetable.genetic.GeneticAlgorithm;
import com.example.Timetable.repository.*;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TimetableService {

    private final TeacherRepository teacherRepo;
    private final SubjectRepository subjectRepo;
    private final StudentGroupRepository groupRepo;
    private final RoomRepository roomRepo;
    private final TimeslotRepository timeslotRepo;
    private final TimetableRepository timetableRepo;

    public TimetableService(TeacherRepository teacherRepo,
                            SubjectRepository subjectRepo,
                            StudentGroupRepository groupRepo,
                            RoomRepository roomRepo,
                            TimeslotRepository timeslotRepo,
                            TimetableRepository timetableRepo) {
        this.teacherRepo = teacherRepo;
        this.subjectRepo = subjectRepo;
        this.groupRepo = groupRepo;
        this.roomRepo = roomRepo;
        this.timeslotRepo = timeslotRepo;
        this.timetableRepo = timetableRepo;
    }

    // Генерира и записва пълното разписание
    public List<Timetable> generateFullSchedule() {
        List<Subject> allSubjects = subjectRepo.findAll();
        List<StudentGroup> allGroups = groupRepo.findAll();
        List<Teacher> allTeachers = teacherRepo.findAll();
        List<Room> allRooms = roomRepo.findAll();
        List<Timeslot> allTimeslots = timeslotRepo.findAll();

        GeneticAlgorithm ga = new GeneticAlgorithm(allSubjects, allGroups, allTeachers, allRooms, allTimeslots);
        List<Timetable> result = ga.run(); // генерира оптимално разписание

        // Изтриваме старото и записваме новото
        timetableRepo.deleteAll();
        timetableRepo.saveAll(result);

        return result;
    }
}
