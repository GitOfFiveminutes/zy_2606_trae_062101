package com.community.parking.service.impl;

import com.community.parking.dto.ParkingRegisterDTO;
import com.community.parking.entity.ParkingRecord;
import com.community.parking.entity.User;
import com.community.parking.entity.Vehicle;
import com.community.parking.repository.ParkingRecordRepository;
import com.community.parking.repository.UserRepository;
import com.community.parking.repository.VehicleRepository;
import com.community.parking.service.ParkingService;
import com.community.parking.vo.ParkingRecordVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class ParkingServiceImpl implements ParkingService {

    @Autowired
    private ParkingRecordRepository parkingRecordRepository;

    @Autowired
    private VehicleRepository vehicleRepository;

    @Autowired
    private UserRepository userRepository;

    @Override
    public ParkingRecordVO registerParking(Long userId, ParkingRegisterDTO dto) {
        Vehicle vehicle = vehicleRepository.findByIdAndUserId(dto.getVehicleId(), userId)
                .orElseThrow(() -> new RuntimeException("车辆不存在或无权限"));

        ParkingRecord existingActive = parkingRecordRepository
                .findByVehicleIdAndIsActiveTrue(dto.getVehicleId()).orElse(null);
        if (existingActive != null) {
            throw new RuntimeException("该车辆已有进行中的停车登记");
        }

        User user = userRepository.findById(userId).orElseThrow(() -> new RuntimeException("用户不存在"));

        ParkingRecord record = new ParkingRecord();
        record.setUserId(userId);
        record.setVehicleId(dto.getVehicleId());
        record.setParkingCode(generateParkingCode());
        record.setExpectedDuration(dto.getExpectedDuration());
        record.setContactPhone(dto.getContactPhone() != null ? dto.getContactPhone() : user.getPhone());
        record.setParkingLocation(dto.getParkingLocation());

        ParkingRecord saved = parkingRecordRepository.save(record);
        return convertToVO(saved, vehicle);
    }

    @Override
    public List<ParkingRecordVO> getMyParkingRecords(Long userId) {
        List<ParkingRecord> records = parkingRecordRepository.findByUserIdOrderByStartTimeDesc(userId);
        return records.stream().map(record -> {
            Vehicle vehicle = vehicleRepository.findById(record.getVehicleId()).orElse(null);
            return convertToVO(record, vehicle);
        }).collect(Collectors.toList());
    }

    @Override
    public ParkingRecordVO getParkingByCode(String parkingCode) {
        ParkingRecord record = parkingRecordRepository.findByParkingCode(parkingCode)
                .orElseThrow(() -> new RuntimeException("停车记录不存在"));
        Vehicle vehicle = vehicleRepository.findById(record.getVehicleId()).orElse(null);
        return convertToVO(record, vehicle);
    }

    @Override
    public void endParking(Long userId, Long recordId) {
        ParkingRecord record = parkingRecordRepository.findById(recordId)
                .orElseThrow(() -> new RuntimeException("停车记录不存在"));

        if (!record.getUserId().equals(userId)) {
            throw new RuntimeException("无权限操作此记录");
        }

        record.setIsActive(false);
        record.setEndTime(LocalDateTime.now());
        parkingRecordRepository.save(record);
    }

    @Override
    public ParkingRecordVO getActiveParkingByVehicle(Long vehicleId) {
        ParkingRecord record = parkingRecordRepository.findByVehicleIdAndIsActiveTrue(vehicleId)
                .orElseThrow(() -> new RuntimeException("该车辆没有进行中的停车登记"));
        Vehicle vehicle = vehicleRepository.findById(vehicleId).orElse(null);
        return convertToVO(record, vehicle);
    }

    private String generateParkingCode() {
        return UUID.randomUUID().toString().replace("-", "").substring(0, 16).toUpperCase();
    }

    private ParkingRecordVO convertToVO(ParkingRecord record, Vehicle vehicle) {
        ParkingRecordVO vo = new ParkingRecordVO();
        vo.setId(record.getId());
        vo.setParkingCode(record.getParkingCode());
        vo.setVehicleId(record.getVehicleId());
        vo.setExpectedDuration(record.getExpectedDuration());
        vo.setContactPhone(record.getContactPhone());
        vo.setParkingLocation(record.getParkingLocation());
        vo.setStartTime(record.getStartTime());
        vo.setEndTime(record.getEndTime());
        vo.setIsActive(record.getIsActive());

        if (vehicle != null) {
            vo.setPlateNumber(vehicle.getPlateNumber());
            vo.setCarType(vehicle.getCarType());
            vo.setColor(vehicle.getColor());
        }

        return vo;
    }
}
