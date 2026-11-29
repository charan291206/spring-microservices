package com.kl.dto;

public record SensorData(Double soilMoisture, Double soilPh, Double temperature,
                         Double humidity, Double rainfall, Boolean abnormal, String alertMessage) {
}