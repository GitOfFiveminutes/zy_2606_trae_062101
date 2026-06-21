package com.community.parking.vo;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class ParkingRecordVO {

    private Long id;
    private String parkingCode;
    private Long vehicleId;
    private String plateNumber;
    private String carType;
    private String color;
    private Integer expectedDuration;
    private String contactPhone;
    private String parkingLocation;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private Boolean isActive;
}
