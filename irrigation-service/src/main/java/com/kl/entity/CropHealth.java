package com.kl.entity;

import java.time.LocalDateTime;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "crop_health_table")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CropHealth {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long fieldId;

    @Column(nullable = false)
    private String owner;

    private String cropName;          // e.g. "Rice"

    private String status;            // HEALTHY, STRESSED, DISEASED, CRITICAL
    private Integer healthScore;      // 0-100
    private String issue;             // e.g. "Low soil moisture", null if none
    private String recommendation;    // e.g. "Irrigate the field"

    private LocalDateTime checkedAt;

    @PrePersist
    void onCreate() {
        if (checkedAt == null) checkedAt = LocalDateTime.now();
    }
}