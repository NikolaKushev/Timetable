package com.example.Timetable.service;

import com.example.Timetable.entity.StudentGroup;
import com.example.Timetable.repository.StudentGroupRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class StudentGroupService {

    private final StudentGroupRepository studentGroupRepository;

    public StudentGroupService(StudentGroupRepository studentGroupRepository) {
        this.studentGroupRepository = studentGroupRepository;
    }

    public List<StudentGroup> getAllGroups() {
        return studentGroupRepository.findAll();
    }

    public Optional<StudentGroup> getGroupById(Long id) {
        return studentGroupRepository.findById(id);
    }

    public StudentGroup createGroup(StudentGroup group) {
        return studentGroupRepository.save(group);
    }

    public StudentGroup updateGroup(Long id, StudentGroup updatedGroup) {
        return studentGroupRepository.findById(id).map(group -> {
            group.setName(updatedGroup.getName());
            group.setCourse(updatedGroup.getCourse());
            group.setSemester(updatedGroup.getSemester());
            return studentGroupRepository.save(group);
        }).orElseThrow(() -> new RuntimeException("Group not found with id " + id));
    }

    public void deleteGroup(Long id) {
        studentGroupRepository.deleteById(id);
    }
}
