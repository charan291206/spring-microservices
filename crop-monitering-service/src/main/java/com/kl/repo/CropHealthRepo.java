package com.kl.repo;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.kl.entity.CropHealth;

public interface CropHealthRepo extends JpaRepository<CropHealth, Long> {

    List<CropHealth> findByFieldIdOrderByCheckedAtDesc(Long fieldId);

    Optional<CropHealth> findFirstByFieldIdOrderByCheckedAtDesc(Long fieldId);

    List<CropHealth> findByOwner(String owner);

    List<CropHealth> findByStatus(String status);
}