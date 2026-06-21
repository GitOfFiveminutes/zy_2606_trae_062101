package com.community.parking.dto;

import lombok.Data;

@Data
public class MoveCarRequestDTO {

    private String parkingCode;

    private String plateNumber;

    private String requestLocation;

    private String requesterPhone;
}
