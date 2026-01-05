package com.courseiqlearn.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.courseiqlearn.model.Course;

public interface CourseRepository extends JpaRepository<Course, Long> {}
