package com.community.parking.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "parking_record")
public class ParkingRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "vehicle_id", nullable = false)
    private Long vehicleId;

    @Column(name = "parking_code", unique = true, nullable = false, length = 32)
    private String parkingCode;

    @Column(name = "expected_duration")
    private Integer expectedDuration;

    @Column(name = "contact_phone", length = 20)
    private String contactPhone;

    @Column(name = "parking_location", length = 200)
    private String parkingLocation;

    @Column(name = "start_time")
    private LocalDateTime startTime;

    @Column(name = "end_time")
    private LocalDateTime endTime;

    @Column(name = "is_active")
    private Boolean isActive;

    @PrePersist
    protected void onCreate() {
        startTime = LocalDateTime.now();
        isActive = true;
    }
}
