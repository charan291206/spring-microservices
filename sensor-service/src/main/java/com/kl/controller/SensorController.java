package com.kl.controller;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.kl.entity.Sensor;
import com.kl.service.SensorService;

@RestController
@RequestMapping("/sensors")
public class SensorController {

    @Autowired
    SensorService service;

    @PostMapping
    public ResponseEntity<Sensor> add(@RequestBody Sensor s) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.add(s));
    }

    // POST /sensors/simulate?fieldId=1&owner=farmer1
    @PostMapping("/simulate")
    public ResponseEntity<Sensor> simulate(@RequestParam Long fieldId, @RequestParam String owner) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.simulate(fieldId, owner));
    }

    @GetMapping
    public List<Sensor> all() {
        return service.getAll();
    }

    @GetMapping("/{id}")
    public Sensor one(@PathVariable Long id) {
        return service.getById(id);
    }

    @GetMapping("/field/{fieldId}/latest")
    public Sensor latest(@PathVariable Long fieldId) {
        return service.getLatest(fieldId);
    }

    @GetMapping("/field/{fieldId}")
    public List<Sensor> history(@PathVariable Long fieldId) {
        return service.getHistory(fieldId);
    }

    @GetMapping("/field/{fieldId}/range")
    public List<Sensor> range(@PathVariable Long fieldId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime to) {
        return service.getBetween(fieldId, from, to);
    }

    @GetMapping("/field/{fieldId}/alerts")
    public List<Sensor> alerts(@PathVariable Long fieldId) {
        return service.getAlerts(fieldId);
    }

    @GetMapping("/owner/{owner}")
    public List<Sensor> byOwner(@PathVariable String owner) {
        return service.getByOwner(owner);
    }

    @PutMapping("/{id}")
    public Sensor update(@PathVariable Long id, @RequestBody Sensor s) {
        return service.update(id, s);
    }

    @DeleteMapping("/{id}")
    public Map<String, String> delete(@PathVariable Long id) {
        service.delete(id);
        return Map.of("message", "Deleted");
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> badRequest(IllegalArgumentException e) {
        return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
    }
}