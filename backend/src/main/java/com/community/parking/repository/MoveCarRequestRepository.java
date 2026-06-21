package com.community.parking.repository;

import com.community.parking.entity.MoveCarRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MoveCarRequestRepository extends JpaRepository<MoveCarRequest, Long> {

    List<MoveCarRequest> findByVehicleOwnerIdOrderByRequestTimeDesc(Long vehicleOwnerId);

    List<MoveCarRequest> findByRequesterIdOrderByRequestTimeDesc(Long requesterId);

    List<MoveCarRequest> findByParkingRecordIdOrderByRequestTimeDesc(Long parkingRecordId);
}
