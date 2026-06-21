package com.community.parking.service;

import com.community.parking.dto.ParkingRegisterDTO;
import com.community.parking.vo.ParkingRecordVO;

import java.util.List;

public interface ParkingService {

    ParkingRecordVO registerParking(Long userId, ParkingRegisterDTO dto);

    List<ParkingRecordVO> getMyParkingRecords(Long userId);

    ParkingRecordVO getParkingByCode(String parkingCode);

    void endParking(Long userId, Long recordId);

    ParkingRecordVO getActiveParkingByVehicle(Long vehicleId);
}
