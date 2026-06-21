package com.community.parking.service.impl;

import com.community.parking.dto.MoveCarRequestDTO;
import com.community.parking.dto.MoveCarResponseDTO;
import com.community.parking.entity.MoveCarRequest;
import com.community.parking.entity.ParkingRecord;
import com.community.parking.entity.User;
import com.community.parking.entity.Vehicle;
import com.community.parking.repository.MoveCarRequestRepository;
import com.community.parking.repository.ParkingRecordRepository;
import com.community.parking.repository.UserRepository;
import com.community.parking.repository.VehicleRepository;
import com.community.parking.service.MoveCarService;
import com.community.parking.vo.MoveCarRequestVO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class MoveCarServiceImpl implements MoveCarService {

    private static final Logger logger = LoggerFactory.getLogger(MoveCarServiceImpl.class);

    @Autowired
    private MoveCarRequestRepository moveCarRequestRepository;

    @Autowired
    private ParkingRecordRepository parkingRecordRepository;

    @Autowired
    private VehicleRepository vehicleRepository;

    @Autowired
    private UserRepository userRepository;

    @Override
    public MoveCarRequestVO createRequest(MoveCarRequestDTO dto, Long requesterId) {
        if (requesterId == null) {
            throw new RuntimeException("用户未登录，请先登录");
        }

        ParkingRecord parkingRecord = null;

        if (dto.getParkingCode() != null && !dto.getParkingCode().isEmpty()) {
            parkingRecord = parkingRecordRepository.findByParkingCode(dto.getParkingCode())
                    .orElseThrow(() -> new RuntimeException("停车码无效或不存在"));
        } else if (dto.getPlateNumber() != null && !dto.getPlateNumber().isEmpty()) {
            Vehicle vehicle = vehicleRepository.findByPlateNumber(dto.getPlateNumber())
                    .orElseThrow(() -> new RuntimeException("未找到该车牌号的车辆"));
            parkingRecord = parkingRecordRepository.findByVehicleIdAndIsActiveTrue(vehicle.getId())
                    .orElseThrow(() -> new RuntimeException("该车辆没有进行中的临时停车登记"));
        } else {
            throw new RuntimeException("请提供停车码或车牌号");
        }

        if (!parkingRecord.getIsActive()) {
            throw new RuntimeException("该停车记录已结束");
        }

        if (requesterId.equals(parkingRecord.getUserId())) {
            throw new RuntimeException("不能对自己的车辆发起挪车请求");
        }

        Vehicle vehicle = vehicleRepository.findById(parkingRecord.getVehicleId())
                .orElseThrow(() -> new RuntimeException("车辆信息不存在"));

        MoveCarRequest request = new MoveCarRequest();
        request.setParkingRecordId(parkingRecord.getId());
        request.setVehicleId(parkingRecord.getVehicleId());
        request.setVehicleOwnerId(parkingRecord.getUserId());
        request.setRequesterId(requesterId);
        request.setRequesterPhone(dto.getRequesterPhone());
        request.setRequestLocation(dto.getRequestLocation());

        MoveCarRequest saved = moveCarRequestRepository.save(request);

        logger.info("挪车请求已创建 - 请求ID: {}, 车主ID: {}, 请求人ID: {}, 请求位置: {}",
                saved.getId(), parkingRecord.getUserId(), requesterId, dto.getRequestLocation());

        sendNotification(parkingRecord.getUserId(), saved);

        return convertToVO(saved, vehicle, parkingRecord);
    }

    @Override
    public MoveCarRequestVO respondToRequest(Long userId, Long requestId, MoveCarResponseDTO dto) {
        if (userId == null) {
            throw new RuntimeException("用户未登录，请先登录");
        }

        MoveCarRequest request = moveCarRequestRepository.findById(requestId)
                .orElseThrow(() -> new RuntimeException("挪车请求不存在"));

        if (!request.getVehicleOwnerId().equals(userId)) {
            throw new RuntimeException("无权限响应此请求");
        }

        if (!"PENDING".equals(request.getResponseStatus())) {
            throw new RuntimeException("该请求已响应过");
        }

        request.setResponseStatus(dto.getResponseStatus());
        request.setResponseTime(LocalDateTime.now());
        request.setResponseRemark(dto.getResponseRemark());

        MoveCarRequest saved = moveCarRequestRepository.save(request);

        Vehicle vehicle = vehicleRepository.findById(request.getVehicleId())
                .orElseThrow(() -> new RuntimeException("车辆信息不存在"));
        ParkingRecord parkingRecord = parkingRecordRepository.findById(request.getParkingRecordId())
                .orElseThrow(() -> new RuntimeException("停车记录不存在"));

        return convertToVO(saved, vehicle, parkingRecord);
    }

    @Override
    public List<MoveCarRequestVO> getReceivedRequests(Long userId) {
        if (userId == null) {
            throw new RuntimeException("用户未登录，请先登录");
        }

        List<MoveCarRequest> requests = moveCarRequestRepository.findByVehicleOwnerIdOrderByRequestTimeDesc(userId);
        return requests.stream().map(request -> {
            Vehicle vehicle = vehicleRepository.findById(request.getVehicleId())
                    .orElseThrow(() -> new RuntimeException("车辆信息不存在"));
            ParkingRecord parkingRecord = parkingRecordRepository.findById(request.getParkingRecordId())
                    .orElseThrow(() -> new RuntimeException("停车记录不存在"));
            return convertToVO(request, vehicle, parkingRecord);
        }).collect(Collectors.toList());
    }

    @Override
    public List<MoveCarRequestVO> getSentRequests(Long userId) {
        if (userId == null) {
            throw new RuntimeException("用户未登录，请先登录");
        }

        List<MoveCarRequest> requests = moveCarRequestRepository.findByRequesterIdOrderByRequestTimeDesc(userId);
        return requests.stream().map(request -> {
            Vehicle vehicle = vehicleRepository.findById(request.getVehicleId())
                    .orElseThrow(() -> new RuntimeException("车辆信息不存在"));
            ParkingRecord parkingRecord = parkingRecordRepository.findById(request.getParkingRecordId())
                    .orElseThrow(() -> new RuntimeException("停车记录不存在"));
            return convertToVO(request, vehicle, parkingRecord);
        }).collect(Collectors.toList());
    }

    private String calculateDisplayStatus(MoveCarRequest request) {
        String status = request.getResponseStatus();
        if (status == null) {
            return "等待响应";
        }
        if ("ARRIVED".equals(status) && request.getResponseTime() != null) {
            LocalDateTime now = LocalDateTime.now();
            LocalDateTime expectedArrivalTime = request.getResponseTime().plusMinutes(5);
            if (now.isAfter(expectedArrivalTime)) {
                return "已到达";
            } else {
                return "5分钟内到达";
            }
        }
        switch (status) {
            case "PENDING":
                return "等待响应";
            case "DEPARTED":
                return "已出发";
            case "UNABLE":
                return "无法挪车";
            default:
                return status;
        }
    }

    @Override
    public MoveCarRequestVO getRequestDetail(Long userId, Long requestId) {
        if (userId == null) {
            throw new RuntimeException("用户未登录，请先登录");
        }

        MoveCarRequest request = moveCarRequestRepository.findById(requestId)
                .orElseThrow(() -> new RuntimeException("挪车请求不存在"));

        boolean isOwner = request.getVehicleOwnerId().equals(userId);
        boolean isRequester = request.getRequesterId().equals(userId);

        if (!isOwner && !isRequester) {
            throw new RuntimeException("无权限查看此请求");
        }

        Vehicle vehicle = vehicleRepository.findById(request.getVehicleId())
                .orElseThrow(() -> new RuntimeException("车辆信息不存在"));
        ParkingRecord parkingRecord = parkingRecordRepository.findById(request.getParkingRecordId())
                .orElseThrow(() -> new RuntimeException("停车记录不存在"));

        return convertToVO(request, vehicle, parkingRecord);
    }

    private void sendNotification(Long ownerId, MoveCarRequest request) {
        User owner = userRepository.findById(ownerId)
                .orElseThrow(() -> new RuntimeException("车主信息不存在"));
        logger.info("【模拟短信通知】向 {} 发送挪车请求，请求位置：{}",
                owner.getPhone(), request.getRequestLocation());
        logger.info("【应用内消息】您有新的挪车请求，请尽快处理！");
    }

    private MoveCarRequestVO convertToVO(MoveCarRequest request, Vehicle vehicle, ParkingRecord parkingRecord) {
        MoveCarRequestVO vo = new MoveCarRequestVO();
        vo.setId(request.getId());
        vo.setParkingRecordId(request.getParkingRecordId());
        vo.setVehicleId(request.getVehicleId());
        vo.setVehicleOwnerId(request.getVehicleOwnerId());
        vo.setRequesterId(request.getRequesterId());
        vo.setRequesterPhone(request.getRequesterPhone());
        vo.setRequestLocation(request.getRequestLocation());
        vo.setRequestTime(request.getRequestTime());
        vo.setResponseStatus(request.getResponseStatus());
        vo.setResponseTime(request.getResponseTime());
        vo.setResponseRemark(request.getResponseRemark());
        vo.setDisplayStatus(calculateDisplayStatus(request));

        vo.setPlateNumber(vehicle.getPlateNumber());
        vo.setCarType(vehicle.getCarType());
        vo.setColor(vehicle.getColor());

        vo.setParkingCode(parkingRecord.getParkingCode());

        User owner = userRepository.findById(request.getVehicleOwnerId())
                .orElseThrow(() -> new RuntimeException("车主信息不存在"));
        vo.setVehicleOwnerPhone(owner.getPhone());

        return vo;
    }
}
