package com.kl.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import com.kl.entity.CropHealth;
import com.kl.repo.CropHealthRepo;

@Service
public class CropHealthService {

    @Autowired
    CropHealthRepo repo;

    private final RestClient sensorClient;

    public CropHealthService(RestClient.Builder builder) {
        // "sensor-service" is resolved through Eureka
        this.sensorClient = builder.baseUrl("http://sensor-service").build();
    }

    // ---------- automatic check from sensor data ----------
    public CropHealth checkHealth(Long fieldId, String owner, String cropName) {
        SensorData d = fetchLatestSensor(fieldId);

        int score = 100;
        List<String> issues = new ArrayList<>();
        List<String> actions = new ArrayList<>();

        if (d.soilMoisture() != null) {
            if (d.soilMoisture() < 30) {
                score -= 30; issues.add("Low soil moisture"); actions.add("Irrigate the field");
            } else if (d.soilMoisture() > 80) {
                score -= 20; issues.add("Soil waterlogged"); actions.add("Stop irrigation, improve drainage");
            }
        }
        if (d.soilPh() != null && (d.soilPh() < 5.5 || d.soilPh() > 7.5)) {
            score -= 15; issues.add("Soil pH out of range"); actions.add("Adjust soil pH (lime or sulphur)");
        }
        if (d.temperature() != null && (d.temperature() < 5 || d.temperature() > 40)) {
            score -= 20; issues.add("Extreme temperature"); actions.add("Provide shade or cover");
        }
        if (d.humidity() != null && d.humidity() > 90) {
            score -= 10; issues.add("High humidity, fungal risk"); actions.add("Monitor for fungal disease");
        }
        score = Math.max(score, 0);

        CropHealth h = new CropHealth();
        h.setFieldId(fieldId);
        h.setOwner(owner);
        h.setCropName(cropName);
        h.setHealthScore(score);
        h.setStatus(score >= 80 ? "HEALTHY" : score >= 50 ? "STRESSED" : "CRITICAL");
        h.setIssue(issues.isEmpty() ? null : String.join("; ", issues));
        h.setRecommendation(actions.isEmpty() ? "No action needed" : String.join("; ", actions));
        return repo.save(h);
    }

    private SensorData fetchLatestSensor(Long fieldId) {
        try {
            SensorData d = sensorClient.get()
                    .uri("/sensors/field/{id}/latest", fieldId)
                    .retrieve()
                    .body(SensorData.class);
            if (d == null) throw new IllegalArgumentException("No sensor data for field " + fieldId);
            return d;
        } catch (RestClientException e) {
            throw new IllegalArgumentException("Could not get sensor data for field " + fieldId
                    + " (is sensor-service running and does the field have readings?)");
        }
    }

    // ---------- manual CRUD ----------
    public CropHealth add(CropHealth h) {
        if (h.getFieldId() == null || h.getOwner() == null || h.getOwner().isBlank())
            throw new IllegalArgumentException("fieldId and owner are required");
        h.setId(null);
        return repo.save(h);
    }

    public CropHealth getById(Long id) {
        return repo.findById(id).orElseThrow(() -> new IllegalArgumentException("Record not found: " + id));
    }

    public List<CropHealth> getAll() {
        return repo.findAll();
    }

    public List<CropHealth> getByField(Long fieldId) {
        return repo.findByFieldIdOrderByCheckedAtDesc(fieldId);
    }

    public CropHealth getLatestByField(Long fieldId) {
        return repo.findFirstByFieldIdOrderByCheckedAtDesc(fieldId)
                .orElseThrow(() -> new IllegalArgumentException("No health records for field " + fieldId));
    }

    public List<CropHealth> getByOwner(String owner) {
        return repo.findByOwner(owner);
    }

    public List<CropHealth> getByStatus(String status) {
        return repo.findByStatus(status.toUpperCase());
    }

    public CropHealth update(Long id, CropHealth in) {
        CropHealth h = getById(id);
        h.setCropName(in.getCropName());
        h.setStatus(in.getStatus());
        h.setHealthScore(in.getHealthScore());
        h.setIssue(in.getIssue());
        h.setRecommendation(in.getRecommendation());
        return repo.save(h);
    }

    public void delete(Long id) {
        getById(id);
        repo.deleteById(id);
    }

    // minimal copy of the sensor-service response
    record SensorData(Double soilMoisture, Double soilPh, Double temperature,
                      Double humidity, Double rainfall, Boolean abnormal, String alertMessage) {
    }
}