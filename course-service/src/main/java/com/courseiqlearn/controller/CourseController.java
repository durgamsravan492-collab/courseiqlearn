package com.courseiqlearn.controller;

import com.courseiqlearn.dto.CourseDTO;
import com.courseiqlearn.model.Course;
import com.courseiqlearn.service.CourseService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/courses")
public class CourseController {
    private final CourseService courseService;

    public CourseController(CourseService courseService) {
        this.courseService = courseService;
    }

    @GetMapping
    public List<CourseDTO> getAllCourses() {
        return courseService.getAllCourses().stream().map(CourseDTO::fromEntity).collect(Collectors.toList());
    }

    @GetMapping("/{id}")
    public ResponseEntity<CourseDTO> getCourse(@PathVariable Long id) {
        Optional<Course> course = courseService.getCourse(id);
        return course.map(c -> ResponseEntity.ok(CourseDTO.fromEntity(c))).orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<CourseDTO> createCourse(@Valid @RequestBody CourseDTO dto) {
        Course toSave = CourseDTO.toEntity(dto);
        Course saved = courseService.createCourse(toSave);
        return ResponseEntity.created(URI.create("/api/courses/" + saved.getId())).body(CourseDTO.fromEntity(saved));
    }

    @PutMapping("/{id}")
    public ResponseEntity<CourseDTO> updateCourse(@PathVariable Long id, @Valid @RequestBody CourseDTO dto) {
        Optional<Course> existing = courseService.getCourse(id);
        if (existing.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        Course toSave = CourseDTO.toEntity(dto);
        toSave.setId(id);
        Course updated = courseService.createCourse(toSave);
        return ResponseEntity.ok(CourseDTO.fromEntity(updated));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCourse(@PathVariable Long id) {
        Optional<Course> existing = courseService.getCourse(id);
        if (existing.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        courseService.deleteCourse(id);
        return ResponseEntity.noContent().build();
    }
}
