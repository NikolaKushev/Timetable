package com.example.Timetable.service;

import com.example.Timetable.entity.Subject;
import com.example.Timetable.repository.SubjectRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class SubjectService {

    private final SubjectRepository subjectRepository;

    public SubjectService(SubjectRepository subjectRepository) {
        this.subjectRepository = subjectRepository;
    }

    public List<Subject> getAllSubjects() {
        return subjectRepository.findAll();
    }

    public Optional<Subject> getSubjectById(Long id) {
        return subjectRepository.findById(id);
    }

    public Subject createSubject(Subject subject) {
        return subjectRepository.save(subject);
    }

    public Subject updateSubject(Long id, Subject subjectDetails) {
        return subjectRepository.findById(id)
                .map(subject -> {
                    subject.setName(subjectDetails.getName());
                    subject.setType(subjectDetails.getType());
                    subject.setLabHoursPerWeek(subjectDetails.getLabHoursPerWeek());
                    subject.setSeminarHoursPerWeek(subjectDetails.getSeminarHoursPerWeek());
                    subject.setLectureHoursPerWeek(subjectDetails.getLectureHoursPerWeek());
                    subject.setTeacher(subjectDetails.getTeacher());
                    subject.setCourse(subjectDetails.getCourse());
                    subject.setSemester(subjectDetails.getSemester());
                    return subjectRepository.save(subject);
                })
                .orElseThrow(() -> new RuntimeException("Subject not found with id " + id));
    }

    public void deleteSubject(Long id) {
        subjectRepository.deleteById(id);
    }
}
