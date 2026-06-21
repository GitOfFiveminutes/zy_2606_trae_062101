package com.community.parking.service;

import com.community.parking.dto.VehicleAddDTO;
import com.community.parking.entity.Vehicle;

import java.util.List;

public interface VehicleService {

    void addVehicle(Long userId, VehicleAddDTO dto);

    List<Vehicle> getMyVehicles(Long userId);

    Vehicle getVehicleById(Long vehicleId);

    void updateVehicle(Long userId, Long vehicleId, VehicleAddDTO dto);

    void deleteVehicle(Long userId, Long vehicleId);
}
