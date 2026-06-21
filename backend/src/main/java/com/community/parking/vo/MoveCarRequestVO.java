package com.community.parking.vo;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class MoveCarRequestVO {

    private Long id;
    private Long parkingRecordId;
    private Long vehicleId;
    private String plateNumber;
    private String carType;
    private String color;
    private Long vehicleOwnerId;
    private String vehicleOwnerPhone;
    private Long requesterId;
    private String requesterPhone;
    private String requestLocation;
    private LocalDateTime requestTime;
    private String responseStatus;
    private LocalDateTime responseTime;
    private String responseRemark;
    private String parkingCode;
    private String displayStatus;
}
