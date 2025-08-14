package com.course.management.Services;

import com.course.management.Clients.CourseClient;
import com.course.management.Clients.StudentClient;
import com.course.management.DTO.CourseDTO;
import com.course.management.DTO.ReviewResponseDTO;
import com.course.management.DTO.StudentDTO;
import com.course.management.Models.Review;
import com.course.management.Repositories.ReviewRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final StudentClient studentClient;
    private final CourseClient courseClient;

    public ReviewService(ReviewRepository reviewRepository,
                         StudentClient studentClient,
                         CourseClient courseClient) {
        this.reviewRepository = reviewRepository;
        this.studentClient = studentClient;
        this.courseClient = courseClient;
    }

    public List<ReviewResponseDTO> getAllReviews() {
        return reviewRepository.findAll().stream()
                .map(this::mapToResponseDTO)
                .collect(Collectors.toList());
    }

    public ReviewResponseDTO getReviewById(Long id) {
        Review review = reviewRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Review not found"));
        return mapToResponseDTO(review);
    }

    public List<ReviewResponseDTO> getReviewsByCourseId(Long courseId) {
        return reviewRepository.findByCourseId(courseId).stream()
                .map(this::mapToResponseDTO)
                .collect(Collectors.toList());
    }

    public List<ReviewResponseDTO> getReviewsByStudentId(Long studentId) {
        return reviewRepository.findByStudentId(studentId).stream()
                .map(this::mapToResponseDTO)
                .collect(Collectors.toList());
    }

    public Review saveReview(Review review) {
        return reviewRepository.save(review);
    }

    public void deleteReview(Long id) {
        reviewRepository.deleteById(id);
    }

    private ReviewResponseDTO mapToResponseDTO(Review review) {
        StudentDTO student = studentClient.getStudentById(review.getStudentId());
        CourseDTO course = courseClient.getCourseById(review.getCourseId());

        return new ReviewResponseDTO(
                review.getId(),
                student,
                course,
                review.getRating(),
                review.getComment(),
                review.getCreatedAt()
        );
    }
}
