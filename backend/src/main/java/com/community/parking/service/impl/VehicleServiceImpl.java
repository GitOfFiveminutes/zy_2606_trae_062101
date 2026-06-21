package com.community.parking.service.impl;

import com.community.parking.dto.VehicleAddDTO;
import com.community.parking.entity.Vehicle;
import com.community.parking.repository.VehicleRepository;
import com.community.parking.service.VehicleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class VehicleServiceImpl implements VehicleService {

    @Autowired
    private VehicleRepository vehicleRepository;

    @Override
    public void addVehicle(Long userId, VehicleAddDTO dto) {
        if (vehicleRepository.existsByPlateNumber(dto.getPlateNumber())) {
            throw new RuntimeException("该车牌号已被绑定");
        }

        Vehicle vehicle = new Vehicle();
        vehicle.setUserId(userId);
        vehicle.setPlateNumber(dto.getPlateNumber());
        vehicle.setCarType(dto.getCarType());
        vehicle.setColor(dto.getColor());

        vehicleRepository.save(vehicle);
    }

    @Override
    public List<Vehicle> getMyVehicles(Long userId) {
        return vehicleRepository.findByUserId(userId);
    }

    @Override
    public Vehicle getVehicleById(Long vehicleId) {
        return vehicleRepository.findById(vehicleId)
                .orElseThrow(() -> new RuntimeException("车辆不存在"));
    }

    @Override
    public void updateVehicle(Long userId, Long vehicleId, VehicleAddDTO dto) {
        Vehicle vehicle = vehicleRepository.findByIdAndUserId(vehicleId, userId)
                .orElseThrow(() -> new RuntimeException("车辆不存在或无权限"));

        if (!vehicle.getPlateNumber().equals(dto.getPlateNumber())
                && vehicleRepository.existsByPlateNumber(dto.getPlateNumber())) {
            throw new RuntimeException("该车牌号已被绑定");
        }

        vehicle.setPlateNumber(dto.getPlateNumber());
        vehicle.setCarType(dto.getCarType());
        vehicle.setColor(dto.getColor());

        vehicleRepository.save(vehicle);
    }

    @Override
    public void deleteVehicle(Long userId, Long vehicleId) {
        Vehicle vehicle = vehicleRepository.findByIdAndUserId(vehicleId, userId)
                .orElseThrow(() -> new RuntimeException("车辆不存在或无权限"));

        vehicleRepository.delete(vehicle);
    }
}
