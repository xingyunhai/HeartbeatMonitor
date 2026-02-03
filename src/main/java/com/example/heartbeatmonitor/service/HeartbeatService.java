package com.example.heartbeatmonitor.service;

import com.example.heartbeatmonitor.model.DeviceStatus;
import com.example.heartbeatmonitor.model.Heartbeat;
import com.example.heartbeatmonitor.repository.DeviceStatusRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;

@Service
@Slf4j
public class HeartbeatService {

    @Autowired
    private DeviceStatusRepository deviceStatusRepository;

    // 超时时间设置为1分钟
    private static final int HEARTBEAT_TIMEOUT_MINUTES = 1;

    /**
     * 处理心跳请求
     */
    public void processHeartbeat(Heartbeat heartbeat) {
        String deviceId = heartbeat.getDeviceId();
        DeviceStatus deviceStatus = deviceStatusRepository.findByDeviceId(deviceId);

        LocalDateTime now = LocalDateTime.now();

        if (deviceStatus == null) {
            // 新设备
            deviceStatus = new DeviceStatus();
            deviceStatus.setDeviceId(deviceId);
            deviceStatus.setLastHeartbeat(now);
            deviceStatus.setStatus("ONLINE");
            log.info("新设备注册: {}", deviceId);
        } else {
            // 更新现有设备
            deviceStatus.setLastHeartbeat(now);
            deviceStatus.setStatus("ONLINE");
            log.debug("设备心跳更新: {}", deviceId);
        }

        deviceStatusRepository.save(deviceStatus);
    }

    /**
     * 定期检查设备状态（每分钟执行一次）
     */
    @Scheduled(fixedRate = 60000) // 每60秒执行一次
    public void checkDeviceStatus() {
        LocalDateTime cutoffTime = LocalDateTime.now().minusMinutes(HEARTBEAT_TIMEOUT_MINUTES);

        List<DeviceStatus> offlineDevices = deviceStatusRepository.findDevicesWithOldHeartbeat(cutoffTime);

        for (DeviceStatus device : offlineDevices) {
            if ("ONLINE".equals(device.getStatus())) {
                device.setStatus("OFFLINE");
                deviceStatusRepository.save(device);
                log.warn("设备状态变更为离线: {}", device.getDeviceId());
            }
        }
    }

    /**
     * 获取所有设备状态
     */
    public List<DeviceStatus> getAllDevices() {
        return deviceStatusRepository.findAllByOrderByStatusAscLastHeartbeatDesc();
    }

    /**
     * 获取离线设备列表
     */
    public List<DeviceStatus> getOfflineDevices() {
        LocalDateTime cutoffTime = LocalDateTime.now().minusMinutes(HEARTBEAT_TIMEOUT_MINUTES);
        return deviceStatusRepository.findDevicesWithOldHeartbeat(cutoffTime);
    }

    /**
     * 获取在线设备数量
     */
    public long getOnlineDeviceCount() {
        return getAllDevices().stream()
                .filter(device -> "ONLINE".equals(device.getStatus()))
                .count();
    }

    /**
     * 获取离线设备数量
     */
    public long getOfflineDeviceCount() {
        return getAllDevices().stream()
                .filter(device -> "OFFLINE".equals(device.getStatus()))
                .count();
    }
}