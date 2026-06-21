package com.community.parking.repository;

import com.community.parking.entity.ParkingRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ParkingRecordRepository extends JpaRepository<ParkingRecord, Long> {

    Optional<ParkingRecord> findByParkingCode(String parkingCode);

    List<ParkingRecord> findByUserIdOrderByStartTimeDesc(Long userId);

    Optional<ParkingRecord> findByVehicleIdAndIsActiveTrue(Long vehicleId);

    List<ParkingRecord> findByUserIdAndIsActiveTrue(Long userId);
}
