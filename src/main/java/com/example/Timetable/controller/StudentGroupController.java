package com.example.Timetable.controller;

import com.example.Timetable.entity.StudentGroup;
import com.example.Timetable.service.StudentGroupService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
@RestController
@RequestMapping("/groups")
public class StudentGroupController {

    private final StudentGroupService studentGroupService;

    public StudentGroupController(StudentGroupService studentGroupService) {
        this.studentGroupService = studentGroupService;
    }

    @GetMapping
    public ResponseEntity<List<StudentGroup>> getAllGroups() {
        return ResponseEntity.ok(studentGroupService.getAllGroups());
    }

    @GetMapping("/{id}")
    public ResponseEntity<StudentGroup> getGroupById(@PathVariable Long id) {
        return studentGroupService.getGroupById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<StudentGroup> createGroup(@RequestBody StudentGroup group) {
        return ResponseEntity.ok(studentGroupService.createGroup(group));
    }

    @PutMapping("/{id}")
    public ResponseEntity<StudentGroup> updateGroup(@PathVariable Long id, @RequestBody StudentGroup group) {
        return ResponseEntity.ok(studentGroupService.updateGroup(id, group));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteGroup(@PathVariable Long id) {
        studentGroupService.deleteGroup(id);
        return ResponseEntity.noContent().build();
    }
}
