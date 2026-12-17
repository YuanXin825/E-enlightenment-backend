package com.zlw.eenlightenmentbackend.modules.course.repository;

import com.zlw.eenlightenmentbackend.modules.course.model.entity.Subject;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SubjectRepository extends JpaRepository<Subject, UUID> {
    List<Subject> findByIsActiveTrueOrderBySortOrderAsc();
    Optional<Subject> findByCodeAndIsActiveTrue(String code);
}
