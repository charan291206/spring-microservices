package com.kl.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import com.kl.dto.SensorData;

@FeignClient(name = "sensor-service")
public interface SensorClient {

    @GetMapping("/sensors/field/{fieldId}/latest")
    SensorData getLatest(@PathVariable("fieldId") Long fieldId);
}