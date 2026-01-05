package com.courseiqlearn.service;

import com.courseiqlearn.model.Course;
import com.courseiqlearn.repository.CourseRepository;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
public class CourseServiceImpl implements CourseService {
    private final CourseRepository courseRepository;
    public CourseServiceImpl(CourseRepository courseRepository) {
        this.courseRepository = courseRepository;
    }
    public List<Course> getAllCourses() { return courseRepository.findAll(); }
    public Optional<Course> getCourse(Long id) { return courseRepository.findById(id); }
    public Course createCourse(Course course) { return courseRepository.save(course); }
    public void deleteCourse(Long id) { courseRepository.deleteById(id); }
}
