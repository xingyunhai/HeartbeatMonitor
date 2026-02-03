package com.example.heartbeatmonitor.controller;

import com.example.heartbeatmonitor.model.DeviceStatus;
import com.example.heartbeatmonitor.service.HeartbeatService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
public class MonitorController {

    @Autowired
    private HeartbeatService heartbeatService;

    /**
     * 监控主页面
     */
    @GetMapping("/")
    public String monitorPage(Model model) {
        List<DeviceStatus> allDevices = heartbeatService.getAllDevices();
        List<DeviceStatus> offlineDevices = heartbeatService.getOfflineDevices();

        model.addAttribute("devices", allDevices);
        model.addAttribute("offlineDevices", offlineDevices);
        model.addAttribute("onlineCount", heartbeatService.getOnlineDeviceCount());
        model.addAttribute("offlineCount", heartbeatService.getOfflineDeviceCount());
        model.addAttribute("totalCount", allDevices.size());
        model.addAttribute("currentTime", LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));

        return "monitor";
    }

    /**
     * 获取设备状态数据（用于AJAX更新）
     */
    @GetMapping("/api/devices")
    public ResponseEntity<?> getDevices() {
        return ResponseEntity.ok(heartbeatService.getAllDevices());
    }

    /**
     * 获取离线设备数据
     */
    @GetMapping("/api/devices/offline")
    public ResponseEntity<?> getOfflineDevices() {
        return ResponseEntity.ok(heartbeatService.getOfflineDevices());
    }

    @GetMapping("/api/system/status")
    @ResponseBody
    public Map<String, Object> getSystemStatus() {
        Map<String, Object> status = new HashMap<>();
        status.put("totalDevices", heartbeatService.getAllDevices().size());
        status.put("onlineDevices", heartbeatService.getOnlineDeviceCount());
        status.put("offlineDevices", heartbeatService.getOfflineDeviceCount());
        status.put("systemUptime", "24小时");
        status.put("lastCheck", LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        status.put("heartbeatInterval", "30秒");
        status.put("timeoutThreshold", "1分钟");
        return status;
    }
}