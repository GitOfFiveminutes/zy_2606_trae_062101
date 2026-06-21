package com.community.parking.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ParkingRegisterDTO {

    @NotNull(message = "车辆ID不能为空")
    private Long vehicleId;

    private Integer expectedDuration;

    private String contactPhone;

    private String parkingLocation;
}
