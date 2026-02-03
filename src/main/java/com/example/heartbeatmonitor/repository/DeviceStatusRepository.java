package com.example.heartbeatmonitor.repository;

import com.example.heartbeatmonitor.model.DeviceStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface DeviceStatusRepository extends JpaRepository<DeviceStatus, Long> {

    DeviceStatus findByDeviceId(String deviceId);

    List<DeviceStatus> findAllByOrderByStatusAscLastHeartbeatDesc();

    @Query("SELECT d FROM DeviceStatus d WHERE d.lastHeartbeat < :cutoffTime")
    List<DeviceStatus> findDevicesWithOldHeartbeat(@Param("cutoffTime") LocalDateTime cutoffTime);

    @Modifying
    @Transactional
    @Query("UPDATE DeviceStatus d SET d.status = 'OFFLINE' WHERE d.lastHeartbeat < :cutoffTime")
    int updateOfflineStatus(@Param("cutoffTime") LocalDateTime cutoffTime);
}