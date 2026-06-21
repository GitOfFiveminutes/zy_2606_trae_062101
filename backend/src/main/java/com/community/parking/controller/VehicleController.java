package com.community.parking.controller;

import com.community.parking.common.Result;
import com.community.parking.dto.VehicleAddDTO;
import com.community.parking.entity.Vehicle;
import com.community.parking.service.VehicleService;
import com.community.parking.util.UserContext;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/vehicle")
public class VehicleController {

    @Autowired
    private VehicleService vehicleService;

    @PostMapping
    public Result<Void> addVehicle(@Valid @RequestBody VehicleAddDTO dto) {
        Long userId = UserContext.getUserId();
        vehicleService.addVehicle(userId, dto);
        return Result.success();
    }

    @GetMapping
    public Result<List<Vehicle>> getMyVehicles() {
        Long userId = UserContext.getUserId();
        List<Vehicle> vehicles = vehicleService.getMyVehicles(userId);
        return Result.success(vehicles);
    }

    @GetMapping("/{id}")
    public Result<Vehicle> getVehicle(@PathVariable Long id) {
        Vehicle vehicle = vehicleService.getVehicleById(id);
        return Result.success(vehicle);
    }

    @PutMapping("/{id}")
    public Result<Void> updateVehicle(@PathVariable Long id, @Valid @RequestBody VehicleAddDTO dto) {
        Long userId = UserContext.getUserId();
        vehicleService.updateVehicle(userId, id, dto);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> deleteVehicle(@PathVariable Long id) {
        Long userId = UserContext.getUserId();
        vehicleService.deleteVehicle(userId, id);
        return Result.success();
    }
}
