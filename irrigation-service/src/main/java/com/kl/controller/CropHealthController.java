package com.kl.controller;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.kl.entity.CropHealth;
import com.kl.service.CropHealthService;

@RestController
@RequestMapping("/crops")
public class CropHealthController {

    @Autowired
    CropHealthService service;

    // POST /crops/health/check?fieldId=1&owner=farmer1&cropName=Rice
    @PostMapping("/health/check")
    public ResponseEntity<CropHealth> check(@RequestParam Long fieldId, @RequestParam String owner,
            @RequestParam(required = false) String cropName) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.checkHealth(fieldId, owner, cropName));
    }

    @PostMapping("/health")
    public ResponseEntity<CropHealth> add(@RequestBody CropHealth h) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.add(h));
    }

    @GetMapping("/health")
    public List<CropHealth> all() {
        return service.getAll();
    }

    @GetMapping("/health/{id}")
    public CropHealth one(@PathVariable Long id) {
        return service.getById(id);
    }

    @GetMapping("/health/field/{fieldId}")
    public List<CropHealth> byField(@PathVariable Long fieldId) {
        return service.getByField(fieldId);
    }

    @GetMapping("/health/field/{fieldId}/latest")
    public CropHealth latest(@PathVariable Long fieldId) {
        return service.getLatestByField(fieldId);
    }

    @GetMapping("/health/owner/{owner}")
    public List<CropHealth> byOwner(@PathVariable String owner) {
        return service.getByOwner(owner);
    }

    @GetMapping("/health/status/{status}")
    public List<CropHealth> byStatus(@PathVariable String status) {
        return service.getByStatus(status);
    }

    @PutMapping("/health/{id}")
    public CropHealth update(@PathVariable Long id, @RequestBody CropHealth h) {
        return service.update(id, h);
    }

    @DeleteMapping("/health/{id}")
    public Map<String, String> delete(@PathVariable Long id) {
        service.delete(id);
        return Map.of("message", "Deleted");
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> badRequest(IllegalArgumentException e) {
        return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
    }
}