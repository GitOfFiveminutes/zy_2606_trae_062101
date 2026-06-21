package com.community.parking.controller;

import com.community.parking.common.Result;
import com.community.parking.dto.ParkingRegisterDTO;
import com.community.parking.service.ParkingService;
import com.community.parking.util.UserContext;
import com.community.parking.vo.ParkingRecordVO;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/parking")
public class ParkingController {

    @Autowired
    private ParkingService parkingService;

    @PostMapping("/register")
    public Result<ParkingRecordVO> registerParking(@Valid @RequestBody ParkingRegisterDTO dto) {
        Long userId = UserContext.getUserId();
        ParkingRecordVO vo = parkingService.registerParking(userId, dto);
        return Result.success(vo);
    }

    @GetMapping("/my")
    public Result<List<ParkingRecordVO>> getMyParkingRecords() {
        Long userId = UserContext.getUserId();
        List<ParkingRecordVO> records = parkingService.getMyParkingRecords(userId);
        return Result.success(records);
    }

    @GetMapping("/scan/{code}")
    public Result<ParkingRecordVO> scanParkingCode(@PathVariable String code) {
        ParkingRecordVO vo = parkingService.getParkingByCode(code);
        return Result.success(vo);
    }

    @GetMapping("/vehicle/{vehicleId}/active")
    public Result<ParkingRecordVO> getActiveParking(@PathVariable Long vehicleId) {
        ParkingRecordVO vo = parkingService.getActiveParkingByVehicle(vehicleId);
        return Result.success(vo);
    }

    @PutMapping("/{id}/end")
    public Result<Void> endParking(@PathVariable Long id) {
        Long userId = UserContext.getUserId();
        parkingService.endParking(userId, id);
        return Result.success();
    }
}
