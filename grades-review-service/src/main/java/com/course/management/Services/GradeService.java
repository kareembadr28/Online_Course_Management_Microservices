package com.course.management.Services;

import com.course.management.DTO.CourseStatsDTO;
import com.course.management.DTO.StudentGradeDTO;
import com.course.management.Exceptions.GradeNotFoundException;
import com.course.management.Models.Grade;
import com.course.management.Repositories.GradeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.List;

@Service
public class GradeService {

    private final GradeRepository gradeRepository;
    private final RestTemplate restTemplate;

    @Autowired
    public GradeService(GradeRepository gradeRepository, RestTemplate restTemplate) {
        this.gradeRepository = gradeRepository;
        this.restTemplate = restTemplate;
    }

    public List<StudentGradeDTO> getTopNStudentsByCourse(Long courseId, int limit) {
        if (limit <= 0) {
            throw new IllegalArgumentException("Limit must be greater than zero");
        }


        List<Grade> grades = gradeRepository.findByCourseIdOrderByScoreDesc(courseId)
                .stream()
                .limit(limit)
                .toList();

        return grades.stream().map(grade -> {
            String studentName = restTemplate.getForObject(
                    "http://student-service/api/students/" + grade.getStudentId() + "/name",
                    String.class
            );
            return new StudentGradeDTO(studentName, grade.getScore());
        }).toList();
    }


    public CourseStatsDTO getCourseStats(Long courseId) {
        List<Grade> grades = gradeRepository.findByCourseId(courseId);

        if (grades.isEmpty()) {
            return new CourseStatsDTO(courseId, "Unknown", 0L, 0.0, 0.0);
        }


        String courseName = restTemplate.getForObject(
                "http://course-service/api/courses/" + courseId + "/name",
                String.class
        );

        long studentCount = grades.stream().map(Grade::getStudentId).distinct().count();
        double mean = grades.stream().mapToDouble(Grade::getScore).average().orElse(0.0);

        List<Double> sortedScores = grades.stream()
                .map(Grade::getScore)
                .sorted()
                .toList();

        double median;
        int size = sortedScores.size();
        if (size % 2 == 0) {
            median = (sortedScores.get(size / 2 - 1) + sortedScores.get(size / 2)) / 2;
        } else {
            median = sortedScores.get(size / 2);
        }

        return new CourseStatsDTO(courseId, courseName, studentCount, mean, median);
    }

    public List<Grade> getGradesByStudent(Long studentId) {
        return gradeRepository.findByStudentId(studentId);
    }

    public List<Grade> getGradesByCourse(Long courseId) {
        return gradeRepository.findByCourseId(courseId);
    }

    public Grade getGradeByStudentAndCourse(Long studentId, Long courseId) {
        return gradeRepository.findByStudentIdAndCourseId(studentId, courseId)
                .orElseThrow(() -> new GradeNotFoundException(
                        "No grade found for student ID: " + studentId + " in course ID: " + courseId
                ));
    }
}
