package com.community.parking.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "move_car_request")
public class MoveCarRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "parking_record_id", nullable = false)
    private Long parkingRecordId;

    @Column(name = "vehicle_id", nullable = false)
    private Long vehicleId;

    @Column(name = "vehicle_owner_id", nullable = false)
    private Long vehicleOwnerId;

    @Column(name = "requester_id")
    private Long requesterId;

    @Column(name = "requester_phone", length = 20)
    private String requesterPhone;

    @Column(name = "request_location", length = 200)
    private String requestLocation;

    @Column(name = "request_time")
    private LocalDateTime requestTime;

    @Column(name = "response_status", length = 30)
    private String responseStatus;

    @Column(name = "response_time")
    private LocalDateTime responseTime;

    @Column(name = "response_remark", length = 500)
    private String responseRemark;

    @PrePersist
    protected void onCreate() {
        requestTime = LocalDateTime.now();
        responseStatus = "PENDING";
    }
}
