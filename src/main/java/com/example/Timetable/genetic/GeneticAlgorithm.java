package com.example.Timetable.genetic;

import com.example.Timetable.entity.*;
import com.example.Timetable.enums.SubjectType;

import java.util.*;

public class GeneticAlgorithm {

    private final List<StudentGroup> groups;
    private final List<Subject> subjects;
    private final List<Teacher> teachers;
    private final List<Room> rooms;
    private final List<Timeslot> timeslots;

    private final int populationSize = 30;
    private final int generations = 400;
    private final double mutationRate = 0.10;
    private final Random random = new Random();

    private List<List<Timetable>> population = new ArrayList<>();

    private final Set<String> globalOccupiedGroupSlots = new HashSet<>();
    private final Set<String> globalOccupiedTeacherSlots = new HashSet<>();
    private final Set<String> globalOccupiedRoomSlots = new HashSet<>();

    private final Map<Integer, Teacher> subjectTeacherCache = new HashMap<>();
    private final Map<String, Room> subjectRoomCache = new HashMap<>();

    public GeneticAlgorithm(List<Subject> allSubjects,
                            List<StudentGroup> allGroups,
                            List<Teacher> allTeachers,
                            List<Room> allRooms,
                            List<Timeslot> allTimeslots) {
        this.subjects = allSubjects;
        this.groups = allGroups;
        this.teachers = allTeachers;
        this.rooms = allRooms;
        this.timeslots = allTimeslots;
    }

    public List<Timetable> run() {
        initializePopulation(populationSize);

        for (int gen = 0; gen < generations; gen++) {
            List<List<Timetable>> newPopulation = new ArrayList<>();
            newPopulation.add(getBest());

            while (newPopulation.size() < populationSize) {
                List<Timetable> parent1 = selectParent();
                List<Timetable> parent2 = selectParent();
                List<Timetable> child = crossover(parent1, parent2);
                mutate(child);
                repairChromosome(child);
                refreshGlobalOccupation(child);
                newPopulation.add(child);
            }

            population = newPopulation;

            List<Timetable> best = getBest();
            FitnessCalculator fc = new FitnessCalculator(best);
            int fitness = fc.getFitness();

            if (fitness >= 95) {
                return best;
            }
        }

        return getBest();
    }

    public List<List<Timetable>> initializePopulation(int popSize) {
        List<List<Timetable>> pop = new ArrayList<>();

        for (int i = 0; i < popSize; i++) {
            List<Timetable> chromosome = new ArrayList<>();

            Set<String> occGroup = new HashSet<>();
            Set<String> occTeacher = new HashSet<>();
            Set<String> occRoom = new HashSet<>();

            for (StudentGroup group : groups) {
                List<Subject> groupSubjects = subjects.stream()
                        .filter(s -> s.getCourse() == group.getCourse() && s.getSemester() == group.getSemester())
                        .toList();

                for (Subject subject : groupSubjects) {
                    Teacher teacher = subjectTeacherCache.computeIfAbsent(
                            subject.getSubjectId(), id -> pickTeacherForSubject(subject));

                    Map<SubjectType, Integer> hoursMap = new LinkedHashMap<>();
                    hoursMap.put(SubjectType.LECTURE, subject.getLectureHoursPerWeek());
                    hoursMap.put(SubjectType.SEMINAR, subject.getSeminarHoursPerWeek());
                    hoursMap.put(SubjectType.LAB, subject.getLabHoursPerWeek());

                    for (Map.Entry<SubjectType, Integer> entry : hoursMap.entrySet()) {
                        SubjectType type = entry.getKey();
                        int count = entry.getValue();

                        for (int h = 0; h < count; h++) {
                            Room room = subjectRoomCache.computeIfAbsent(
                                    cacheKey(subject.getSubjectId(), type),
                                    k -> pickRoomForType(type, group));

                            Timeslot slot = findFreeSlot(group, teacher, room, occGroup, occTeacher, occRoom);
                            if (slot == null) continue;

                            markOccupied(occGroup, occTeacher, occRoom, group, teacher, room, slot);

                            Timetable entryObj = new Timetable();
                            entryObj.setGroup(group);
                            entryObj.setSubject(subject);
                            entryObj.setTeacher(teacher);
                            entryObj.setRoom(room);
                            entryObj.setTimeslot(slot);
                            entryObj.setType(type); // 🔹 задаваме типа
                            chromosome.add(entryObj);
                        }
                    }
                }
            }

            pop.add(chromosome);
            refreshGlobalOccupation(chromosome);
        }

        this.population = pop;
        return pop;
    }

    private List<Timetable> selectParent() {
        int tournamentSize = 3;
        List<List<Timetable>> bucket = new ArrayList<>();
        for (int i = 0; i < tournamentSize; i++) {
            bucket.add(population.get(random.nextInt(populationSize)));
        }
        return bucket.stream()
                .max(Comparator.comparingInt(c -> new FitnessCalculator(c).getFitness()))
                .map(ArrayList::new)
                .orElseGet(() -> new ArrayList<>(population.get(0)));
    }

    private List<Timetable> crossover(List<Timetable> p1, List<Timetable> p2) {
        if (p1.isEmpty()) return new ArrayList<>(p2);
        if (p2.isEmpty()) return new ArrayList<>(p1);
        if (p1.size() != p2.size()) return new ArrayList<>(p1);

        int point = random.nextInt(p1.size());
        List<Timetable> child = new ArrayList<>(p1.size());
        for (int i = 0; i < p1.size(); i++) {
            child.add(cloneEntry(i < point ? p1.get(i) : p2.get(i)));
        }
        return child;
    }

    private void mutate(List<Timetable> chromosome) {
        if (chromosome.isEmpty()) return;

        for (Timetable t : chromosome) {
            if (random.nextDouble() < mutationRate) {
                Set<String> occG = new HashSet<>();
                Set<String> occT = new HashSet<>();
                Set<String> occR = new HashSet<>();
                for (Timetable c : chromosome) {
                    if (c == t) continue;
                    markOccupied(occG, occT, occR, c.getGroup(), c.getTeacher(), c.getRoom(), c.getTimeslot());
                }

                Timeslot newSlot = findFreeSlot(t.getGroup(), t.getTeacher(), t.getRoom(), occG, occT, occR);
                if (newSlot != null) {
                    t.setTimeslot(newSlot);
                } else {
                    Room tryRoom = pickRoomForType(t.getSubject().getType(), t.getGroup());
                    newSlot = findFreeSlot(t.getGroup(), t.getTeacher(), tryRoom, occG, occT, occR);
                    if (newSlot != null) {
                        t.setRoom(tryRoom);
                        t.setTimeslot(newSlot);
                    }
                }
            }
        }
    }

    private void repairChromosome(List<Timetable> chromosome) {
        Set<String> occG = new HashSet<>();
        Set<String> occT = new HashSet<>();
        Set<String> occR = new HashSet<>();

        for (Timetable t : chromosome) {
            if (t.getTeacher() == null || t.getRoom() == null || t.getTimeslot() == null || t.getGroup() == null)
                continue;

            String gKey = key(t.getGroup(), t.getTimeslot());
            String tKey = key(t.getTeacher(), t.getTimeslot());
            String rKey = key(t.getRoom(), t.getTimeslot());

            if (!occG.contains(gKey) && !occT.contains(tKey) && !occR.contains(rKey)
                    && !globalOccupiedGroupSlots.contains(gKey)
                    && !globalOccupiedTeacherSlots.contains(tKey)
                    && !globalOccupiedRoomSlots.contains(rKey)) {
                markOccupied(occG, occT, occR, t.getGroup(), t.getTeacher(), t.getRoom(), t.getTimeslot());
            } else {
                Timeslot free = findFreeSlot(t.getGroup(), t.getTeacher(), t.getRoom(), occG, occT, occR);
                if (free != null) {
                    t.setTimeslot(free);
                    markOccupied(occG, occT, occR, t.getGroup(), t.getTeacher(), t.getRoom(), free);
                }
            }
        }
    }

    private void refreshGlobalOccupation(List<Timetable> chromosome) {
        for (Timetable t : chromosome) {
            if (t.getGroup() != null && t.getTeacher() != null && t.getRoom() != null && t.getTimeslot() != null) {
                globalOccupiedGroupSlots.add(key(t.getGroup(), t.getTimeslot()));
                globalOccupiedTeacherSlots.add(key(t.getTeacher(), t.getTimeslot()));
                globalOccupiedRoomSlots.add(key(t.getRoom(), t.getTimeslot()));
            }
        }
    }

    private Teacher pickTeacherForSubject(Subject subject) {
        List<Teacher> qualified = teachers.stream()
                .filter(t -> t.getSubjects() != null && t.getSubjects().contains(subject))
                .toList();
        if (!qualified.isEmpty()) return qualified.get(random.nextInt(qualified.size()));
        return teachers.get(random.nextInt(teachers.size()));
    }

    private Room pickRoomForType(SubjectType type, StudentGroup group) {
        List<Room> suitable = rooms.stream()
                .filter(r -> r.getType() == type && r.getCapacity() >= group.getStudentsCount())
                .toList();
        if (!suitable.isEmpty()) return suitable.get(random.nextInt(suitable.size()));
        return rooms.get(random.nextInt(rooms.size()));
    }

    private Timeslot findFreeSlot(StudentGroup g, Teacher t, Room r,
                                  Set<String> occG, Set<String> occT, Set<String> occR) {
        List<Timeslot> shuffled = new ArrayList<>(timeslots);
        shuffled.sort(Comparator.comparingInt(Timeslot::getTimeslotId));

        for (Timeslot s : shuffled) {
            String gKey = key(g, s);
            String tKey = key(t, s);
            String rKey = key(r, s);

            if (!occG.contains(gKey) && !occT.contains(tKey) && !occR.contains(rKey)
                    && !globalOccupiedGroupSlots.contains(gKey)
                    && !globalOccupiedTeacherSlots.contains(tKey)
                    && !globalOccupiedRoomSlots.contains(rKey)) {
                return s;
            }
        }
        return null;
    }

    private void markOccupied(Set<String> occG, Set<String> occT, Set<String> occR,
                              StudentGroup g, Teacher t, Room r, Timeslot s) {
        occG.add(key(g, s));
        occT.add(key(t, s));
        occR.add(key(r, s));
        globalOccupiedGroupSlots.add(key(g, s));
        globalOccupiedTeacherSlots.add(key(t, s));
        globalOccupiedRoomSlots.add(key(r, s));
    }

    private String key(StudentGroup g, Timeslot s) { return g.getGroupId() + "_" + s.getTimeslotId(); }
    private String key(Teacher t, Timeslot s) { return t.getTeacherId() + "_" + s.getTimeslotId(); }
    private String key(Room r, Timeslot s) { return r.getRoomId() + "_" + s.getTimeslotId(); }
    private String cacheKey(Integer subjectId, SubjectType type) { return subjectId + ":" + type.name(); }

    private Timetable cloneEntry(Timetable src) {
        Timetable t = new Timetable();
        t.setGroup(src.getGroup());
        t.setSubject(src.getSubject());
        t.setTeacher(src.getTeacher());
        t.setRoom(src.getRoom());
        t.setTimeslot(src.getTimeslot());
        return t;
    }

    private List<Timetable> getBest() {
        return population.stream()
                .max(Comparator.comparingInt(c -> new FitnessCalculator(c).getFitness()))
                .map(ArrayList::new)
                .orElseGet(() -> new ArrayList<>(population.get(0)));
    }
}
