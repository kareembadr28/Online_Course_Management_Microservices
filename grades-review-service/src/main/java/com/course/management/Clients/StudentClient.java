package com.course.management.Clients;

import com.course.management.DTO.StudentDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "user-service")
public interface StudentClient {
    @GetMapping("/api/students/{id}")
    StudentDTO getStudentById(@PathVariable Long id);
}
