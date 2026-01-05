package com.courseiqlearn.dto;

import com.courseiqlearn.model.Course;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.util.Objects;

public class CourseDTO {
    private Long id;

    @NotBlank(message = "title is required")
    private String title;

    @NotBlank(message = "description is required")
    private String description;

    @NotNull(message = "price is required")
    @DecimalMin(value = "0.0", inclusive = true, message = "price must be >= 0")
    private BigDecimal price;

    @NotBlank(message = "instructor is required")
    private String instructor;

    private String category;

    private boolean published;

    public CourseDTO() {}

    // Getters and setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public String getInstructor() {
        return instructor;
    }

    public void setInstructor(String instructor) {
        this.instructor = instructor;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public boolean isPublished() {
        return published;
    }

    public void setPublished(boolean published) {
        this.published = published;
    }

    // Mapping helpers
    public static Course toEntity(CourseDTO dto) {
        if (dto == null) return null;
        Course c = new Course();
        c.setId(dto.getId());
        c.setTitle(dto.getTitle());
        c.setDescription(dto.getDescription());
        c.setPrice(dto.getPrice());
        c.setInstructor(dto.getInstructor());
        c.setCategory(dto.getCategory());
        c.setPublished(dto.isPublished());
        return c;
    }

    public static CourseDTO fromEntity(Course c) {
        if (c == null) return null;
        CourseDTO dto = new CourseDTO();
        dto.setId(c.getId());
        dto.setTitle(c.getTitle());
        dto.setDescription(c.getDescription());
        dto.setPrice(c.getPrice());
        dto.setInstructor(c.getInstructor());
        dto.setCategory(c.getCategory());
        dto.setPublished(c.isPublished());
        return dto;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        CourseDTO courseDTO = (CourseDTO) o;
        return published == courseDTO.published && Objects.equals(id, courseDTO.id) && Objects.equals(title, courseDTO.title) && Objects.equals(description, courseDTO.description) && Objects.equals(price, courseDTO.price) && Objects.equals(instructor, courseDTO.instructor) && Objects.equals(category, courseDTO.category);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, title, description, price, instructor, category, published);
    }
}
