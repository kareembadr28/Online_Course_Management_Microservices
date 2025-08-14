package com.education.platform.CourseEnrollmentService.Repository;
import com.education.platform.CourseEnrollmentService.Model.Course;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface CourseRepository extends JpaRepository<Course,Long> {

    List<Course> findByCategoryName(String categoryName);


    @Query("select c from Course c where c.publisherId = :publisherId")
    List<Course> findByPublisherId(@Param("publisherId") Long publisherId);

    List<Course> findByReleaseDateAfter(LocalDate date);

    List<Course> findByReleaseDateBetween(LocalDate startDate, LocalDate endDate);

    @Query("select c from Course c join c.enrollmentIds e group by c having count(e) > :minStudents")
    List<Course> findByMinEnrollments(@Param("minStudents") long minStudents);

    List<Course> findByMark(double mark);

    List<Course> findByMarkGreaterThan(double mark);

    List<Course> findByMarkLessThan(double mark);

    List<Course> findByMarkBetween(double minMark, double maxMark);





}
