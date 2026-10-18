package com.school.specification;

import com.school.entity.Student;
import com.school.enums.Gender;
import com.school.enums.UserStatus;
import org.springframework.data.jpa.domain.Specification;

public class StudentSpecification {

    public static Specification<Student> hasClass(Long classId) {
        return (root, query, cb) -> classId == null ? null : cb.equal(root.get("schoolClass").get("id"), classId);
    }

    public static Specification<Student> hasSection(Long sectionId) {
        return (root, query, cb) -> sectionId == null ? null : cb.equal(root.get("section").get("id"), sectionId);
    }

    public static Specification<Student> hasGender(Gender gender) {
        return (root, query, cb) -> gender == null ? null : cb.equal(root.get("gender"), gender);
    }

    public static Specification<Student> hasStatus(UserStatus status) {
        return (root, query, cb) -> status == null ? null : cb.equal(root.get("status"), status);
    }

    public static Specification<Student> searchBy(String search) {
        return (root, query, cb) -> {
            if (search == null || search.trim().isEmpty()) {
                return null;
            }
            String likePattern = "%" + search.trim().toLowerCase() + "%";
            return cb.or(
                cb.like(cb.lower(root.get("firstName")), likePattern),
                cb.like(cb.lower(root.get("lastName")), likePattern),
                cb.like(cb.lower(root.get("admissionNumber")), likePattern),
                cb.like(cb.lower(root.get("rollNumber")), likePattern)
            );
        };
    }
}
