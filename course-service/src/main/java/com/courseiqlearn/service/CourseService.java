package com.courseiqlearn.service;

import com.courseiqlearn.model.Course;
import java.util.List;
import java.util.Optional;

public interface CourseService {
    List<Course> getAllCourses();
    Optional<Course> getCourse(Long id);
    Course createCourse(Course course);
    void deleteCourse(Long id);
}

