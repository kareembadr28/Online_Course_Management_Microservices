package com.course.management.DTO;

import lombok.*;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ReviewResponseDTO {
    private Long id;
    private StudentDTO student;
    private CourseDTO course;
    private int rating;
    private String comment;
    private LocalDateTime createdAt;
}
