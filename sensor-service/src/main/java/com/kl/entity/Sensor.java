package com.kl.entity;

import java.time.LocalDateTime;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "sensor_table")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Sensor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long sensorCode;

    @Column(nullable = false)
    private Long fieldId;

    @Column(nullable = false)
    private String owner;

    private Double soilMoisture;   // %
    private Double soilPh;         // 0-14
    private Double temperature;    // °C
    private Double humidity;       // %
    private Double rainfall;       // mm

    private Boolean abnormal = false;
    private String alertMessage;

    private LocalDateTime recordedAt;

    @PrePersist
    void onCreate() {
        if (recordedAt == null) recordedAt = LocalDateTime.now();
        if (abnormal == null) abnormal = false;
    }
}