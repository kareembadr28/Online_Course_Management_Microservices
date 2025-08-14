package com.education.platform.CourseEnrollmentService.Model;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Builder @Setter @Getter @AllArgsConstructor @NoArgsConstructor
@Table(name = "courses")
public class Course {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;
    private String title;
    private String description;
    private LocalDate releaseDate;
    private double mark;

    @ManyToOne
    @JoinColumn(name = "category_Id",nullable = false)
    @JsonBackReference("category-courses")
    private Category category;

    private Long publisherId;

    @ElementCollection
    private List<Long> enrollmentIds = new ArrayList<>();

    @ElementCollection
    private List<Long> reviewIds = new ArrayList<>();

    @ElementCollection
    private List<Long> gradeIds = new ArrayList<>();
}
