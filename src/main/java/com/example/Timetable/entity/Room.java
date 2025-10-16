package com.example.Timetable.entity;

import com.example.Timetable.enums.SubjectType;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "room")
public class Room {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer roomId;

    private String number; // номер или име на залата

    private int capacity;

    @Enumerated(EnumType.STRING)
    @Column(name = "type")
    private SubjectType type;
}
