package com.education.platform.CourseEnrollmentService.Service;


import com.education.platform.CourseEnrollmentService.Exceptions.AdminNotFoundException;
import com.education.platform.CourseEnrollmentService.Exceptions.CourseNotFoundException;
import com.education.platform.CourseEnrollmentService.Model.Course;
import com.education.platform.CourseEnrollmentService.Repository.CourseRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.time.LocalDate;
import java.util.List;

@Service
public class CourseService {

    private final CourseRepository courseRepository;
    private final WebClient webClient;


    @Autowired
    public CourseService(CourseRepository courseRepository,WebClient webClient) {
        this.courseRepository = courseRepository;
        this.webClient=webClient;
    }

    public List<Course> getAllCourses() {
        return courseRepository.findAll();
    }

    public Course getCourseById(Long id) {
        return courseRepository.findById(id)
                .orElseThrow(() -> new CourseNotFoundException("Course not found with ID: " + id));
    }

    public List<Course> getCoursesByCategoryName(String categoryName) {
        return courseRepository.findByCategoryName(categoryName);
    }

    public List<Course> getCoursesByPublisherUsername(String username) {
        String serviceUrl = "http://user-service/api/admins/" + username;
        Long publishId= webClient.get()
                .uri(serviceUrl)
                .retrieve()
                .bodyToMono(Long.class)
                .block();

        if (publishId == null) {
            throw new AdminNotFoundException("Admin not found in UserService");
        }

        return courseRepository.findByPublisherId(publishId);
    }

    public List<Course> getCoursesReleasedAfter(LocalDate date) {
        return courseRepository.findByReleaseDateAfter(date);
    }

    public List<Course> getCoursesReleasedBetween(LocalDate startDate, LocalDate endDate) {
        return courseRepository.findByReleaseDateBetween(startDate, endDate);
    }

    public List<Course> getCoursesWithMinEnrollments(int minStudents) {
        return courseRepository.findByMinEnrollments(minStudents);
    }
    @PreAuthorize("hasRole('ADMIN')")
    public Course saveCourse(Course course) {
        return courseRepository.save(course);
    }
    @PreAuthorize("hasRole('ADMIN')")
    public void deleteCourse(Long id) {
        if (!courseRepository.existsById(id)) {
            throw new CourseNotFoundException("Course not found with ID: " + id);
        }
        courseRepository.deleteById(id);
    }

    public List<Course> getCoursesByMark(double mark)
    {
        if(mark<=0)
            throw new IllegalArgumentException("the mark must be greater than 0 ");

        return courseRepository.findByMark(mark);
    }
    public List<Course> getCoursesGreaterThanMark(double mark)
    {
       return courseRepository.findByMarkGreaterThan(mark);
    }

    public List<Course> getCoursesSmallerThanMark(double mark)
    {
        if(mark<=0)
        throw new IllegalArgumentException("the mark must be greater than 0 ");

        return courseRepository.findByMarkLessThan(mark);


    }

    public List<Course> getCoursesBetweenMarks(double minMark,double maxMark)
    {
        if(minMark<=0)
            throw new IllegalArgumentException("the min mark must be greater than 0 ");

        if (maxMark <= minMark)
            throw new IllegalArgumentException("The max mark must be greater than the min mark");


        return courseRepository.findByMarkBetween(minMark,maxMark);



    }

}
