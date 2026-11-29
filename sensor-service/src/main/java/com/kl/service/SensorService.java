package com.kl.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.kl.entity.Sensor;
import com.kl.repo.SensorRepo;

@Service
public class SensorService {

    @Autowired
    SensorRepo repo;

    // save a reading and flag anything out of range
    public Sensor add(Sensor s) {
        if (s.getFieldId() == null || s.getOwner() == null || s.getOwner().isBlank())
            throw new IllegalArgumentException("fieldId and owner are required");
        s.setId(null);
        checkAlerts(s);
        return repo.save(s);
    }

    public Sensor getById(Long id) {
        return repo.findById(id).orElseThrow(() -> new IllegalArgumentException("Reading not found: " + id));
    }

    public List<Sensor> getAll() {
        return repo.findAll();
    }

    // used by irrigation and crop services
    public Sensor getLatest(Long fieldId) {
        return repo.findFirstByFieldIdOrderByRecordedAtDesc(fieldId)
                .orElseThrow(() -> new IllegalArgumentException("No data for field " + fieldId));
    }

    public List<Sensor> getHistory(Long fieldId) {
        return repo.findByFieldIdOrderByRecordedAtDesc(fieldId);
    }

    public List<Sensor> getBetween(Long fieldId, LocalDateTime from, LocalDateTime to) {
        return repo.findByFieldIdAndRecordedAtBetweenOrderByRecordedAtDesc(fieldId, from, to);
    }

    public List<Sensor> getAlerts(Long fieldId) {
        return repo.findByFieldIdAndAbnormalTrueOrderByRecordedAtDesc(fieldId);
    }

    public List<Sensor> getByOwner(String owner) {
        return repo.findByOwner(owner);
    }

    public Sensor update(Long id, Sensor in) {
        Sensor s = getById(id);
        s.setSoilMoisture(in.getSoilMoisture());
        s.setSoilPh(in.getSoilPh());
        s.setTemperature(in.getTemperature());
        s.setHumidity(in.getHumidity());
        s.setRainfall(in.getRainfall());
        checkAlerts(s);
        return repo.save(s);
    }

    public void delete(Long id) {
        getById(id);
        repo.deleteById(id);
    }

    // generate fake but realistic data (no real hardware)
    public Sensor simulate(Long fieldId, String owner) {
        ThreadLocalRandom r = ThreadLocalRandom.current();
        Sensor s = new Sensor();
        s.setFieldId(fieldId);
        s.setOwner(owner);
        s.setSensorCode(1000L + fieldId);
        s.setSoilMoisture(round(r.nextDouble(15, 90)));
        s.setSoilPh(round(r.nextDouble(5.0, 8.0)));
        s.setTemperature(round(r.nextDouble(15, 42)));
        s.setHumidity(round(r.nextDouble(30, 95)));
        s.setRainfall(round(r.nextDouble(0, 20)));
        return add(s);
    }

    // simple rules; adjust ranges to your crops
    private void checkAlerts(Sensor s) {
        List<String> alerts = new ArrayList<>();
        if (s.getSoilMoisture() != null) {
            if (s.getSoilMoisture() < 30) alerts.add("Low soil moisture");
            else if (s.getSoilMoisture() > 80) alerts.add("Soil waterlogged");
        }
        if (s.getSoilPh() != null && (s.getSoilPh() < 5.5 || s.getSoilPh() > 7.5))
            alerts.add("Soil pH out of range");
        if (s.getTemperature() != null && (s.getTemperature() < 5 || s.getTemperature() > 40))
            alerts.add("Extreme temperature");
        if (s.getHumidity() != null && s.getHumidity() > 90)
            alerts.add("Very high humidity");

        s.setAbnormal(!alerts.isEmpty());
        s.setAlertMessage(alerts.isEmpty() ? null : String.join("; ", alerts));
    }

    private double round(double v) {
        return Math.round(v * 10.0) / 10.0;
    }
}