package com.example.heartbeatmonitor.controller;

import com.example.heartbeatmonitor.model.Heartbeat;
import com.example.heartbeatmonitor.service.HeartbeatService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/heartbeat")
@Slf4j
public class HeartbeatController {

    @Autowired
    private HeartbeatService heartbeatService;

    /**
     * 接收安卓设备心跳
     * POST /api/heartbeat
     */
    @PostMapping
    public ResponseEntity<?> receiveHeartbeat(@RequestBody Heartbeat heartbeat) {
        try {
            heartbeatService.processHeartbeat(heartbeat);
            log.info("收到心跳: {}，{}, 时间: {}", heartbeat.getDeviceId(),heartbeat.getDeviceName(), LocalDateTime.now());
            return ResponseEntity.ok().body("{\"status\":\"success\",\"message\":\"Heartbeat received\"}");
        } catch (Exception e) {
            log.error("处理心跳失败", e);
            return ResponseEntity.badRequest().body("{\"status\":\"error\",\"message\":\"Failed to process heartbeat\"}");
        }
    }

    /**
     * 用于测试的简单心跳接口
     * GET /api/heartbeat/test?deviceId=xxx
     */
    @GetMapping("/test")
    public ResponseEntity<?> testHeartbeat(@RequestParam String deviceId) {
        Heartbeat heartbeat = new Heartbeat();
        heartbeat.setDeviceId(deviceId);
        heartbeat.setDeviceName("Test Device");
        heartbeat.setAndroidVersion("11.0");
//        heartbeat.setBatteryLevel(80.5);
//        heartbeat.setAppVersion("1.0.0");

        heartbeatService.processHeartbeat(heartbeat);

        return ResponseEntity.ok().body("{\"status\":\"success\",\"message\":\"Test heartbeat received\"}");
    }
}