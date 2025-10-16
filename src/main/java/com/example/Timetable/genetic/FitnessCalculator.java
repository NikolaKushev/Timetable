package com.example.Timetable.genetic;

import com.example.Timetable.entity.*;
import com.example.Timetable.enums.SubjectType;
import lombok.Getter;

import java.util.*;

public class FitnessCalculator {

    private final List<Timetable> timetableEntries;

    @Getter private int fitness;
    @Getter private int teacherConflicts = 0;
    @Getter private int groupConflicts = 0;
    @Getter private int roomConflicts = 0;
    @Getter private int roomTypeMismatches = 0;
    @Getter private int capacityIssues = 0;
    @Getter private int teacherQualificationIssues = 0;
    @Getter private int timetableGaps = 0; // 🔹 нов показател

    public FitnessCalculator(List<Timetable> timetableEntries) {
        this.timetableEntries = timetableEntries;
        calculateFitness();
    }

    private void calculateFitness() {
        int score = 1000;

        teacherConflicts = 0;
        groupConflicts = 0;
        roomConflicts = 0;
        roomTypeMismatches = 0;
        capacityIssues = 0;
        teacherQualificationIssues = 0;
        timetableGaps = 0;

        Map<String, Set<Teacher>> teacherSchedule = new HashMap<>();
        Map<String, Set<StudentGroup>> groupSchedule = new HashMap<>();
        Map<String, Set<Room>> roomSchedule = new HashMap<>();

        for (Timetable t : timetableEntries) {
            if (t.getTeacher() == null || t.getGroup() == null ||
                    t.getRoom() == null || t.getTimeslot() == null) {
                score -= 20;
                continue;
            }

            Teacher teacher = t.getTeacher();
            StudentGroup group = t.getGroup();
            Room room = t.getRoom();
            Timeslot timeslot = t.getTimeslot();
            Subject subject = t.getSubject();
            SubjectType requiredType = subject.getType();

            String timeslotKey = timeslot.getDayOfWeek() + "_" + timeslot.getStartTime();

            // 🔹 Конфликти
            teacherSchedule.putIfAbsent(timeslotKey, new HashSet<>());
            if (!teacherSchedule.get(timeslotKey).add(teacher)) {
                score -= 15;
                teacherConflicts++;
            }

            groupSchedule.putIfAbsent(timeslotKey, new HashSet<>());
            if (!groupSchedule.get(timeslotKey).add(group)) {
                score -= 15;
                groupConflicts++;
            }

            roomSchedule.putIfAbsent(timeslotKey, new HashSet<>());
            if (!roomSchedule.get(timeslotKey).add(room)) {
                score -= 15;
                roomConflicts++;
            }

            // 🔹 Капацитет
            if (room.getCapacity() < group.getStudentsCount()) {
                score -= 10;
                capacityIssues++;
            } else score += 5;

            // 🔹 Тип на стаята
            if (!room.getType().equals(requiredType)) {
                score -= 10;
                roomTypeMismatches++;
            } else score += 5;

            // 🔹 Квалификация на преподавателя
            if (teacher.getSubjects() == null || !teacher.getSubjects().contains(subject)) {
                score -= 8;
                teacherQualificationIssues++;
            } else score += 5;

            // 🔹 Предпочитани слотове
            if (teacher.getPreferredTimes() != null &&
                    teacher.getPreferredTimes().contains(timeslot)) {
                score += 3;
            }
        }

        // --- 🔹 НОВО: наказание за дупки в програмата (неплътност) ---
        Map<StudentGroup, Map<String, List<Integer>>> groupDaySlots = new HashMap<>();

        for (Timetable cls : timetableEntries) {
            if (cls.getGroup() == null || cls.getTimeslot() == null) continue;
            StudentGroup group = cls.getGroup();
            String day = cls.getTimeslot().getDayOfWeek();
            int slotId = cls.getTimeslot().getTimeslotId();

            groupDaySlots
                    .computeIfAbsent(group, k -> new HashMap<>())
                    .computeIfAbsent(day, k -> new ArrayList<>())
                    .add(slotId);
        }

        for (Map<String, List<Integer>> daySlotsMap : groupDaySlots.values()) {
            for (List<Integer> slots : daySlotsMap.values()) {
                if (slots.size() < 2) continue;
                Collections.sort(slots);
                for (int i = 1; i < slots.size(); i++) {
                    int gap = slots.get(i) - slots.get(i - 1) - 1;
                    if (gap > 0) {
                        timetableGaps += gap;
                        score -= gap * 5; // всяка дупка носи наказание
                    }
                }
            }
        }

        // --- 🔹 нормализиране на фитнеса ---
        this.fitness = Math.max(Math.min(score / 10, 100), 1);
    }

    public String getConflictSummary() {
        return String.format(
                "👨‍🏫 Учители: %d | 👥 Групи: %d | 🏫 Стаи: %d | 🧩 Дупки: %d | 📝 Тип: %d | 👥 Кап: %d | 🎓 Квал: %d",
                teacherConflicts, groupConflicts, roomConflicts,
                timetableGaps, roomTypeMismatches, capacityIssues, teacherQualificationIssues
        );
    }
}
