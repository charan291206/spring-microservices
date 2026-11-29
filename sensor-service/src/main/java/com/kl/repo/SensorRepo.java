package com.kl.repo;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.kl.entity.Sensor;

public interface SensorRepo extends JpaRepository<Sensor, Long> {

    Optional<Sensor> findFirstByFieldIdOrderByRecordedAtDesc(Long fieldId);

    List<Sensor> findByFieldIdOrderByRecordedAtDesc(Long fieldId);

    List<Sensor> findByFieldIdAndRecordedAtBetweenOrderByRecordedAtDesc(
            Long fieldId, LocalDateTime from, LocalDateTime to);

    List<Sensor> findByFieldIdAndAbnormalTrueOrderByRecordedAtDesc(Long fieldId);

    List<Sensor> findByOwner(String owner);
}