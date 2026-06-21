package com.community.parking.service;

import com.community.parking.dto.MoveCarRequestDTO;
import com.community.parking.dto.MoveCarResponseDTO;
import com.community.parking.vo.MoveCarRequestVO;

import java.util.List;

public interface MoveCarService {

    MoveCarRequestVO createRequest(MoveCarRequestDTO dto, Long requesterId);

    MoveCarRequestVO respondToRequest(Long userId, Long requestId, MoveCarResponseDTO dto);

    List<MoveCarRequestVO> getReceivedRequests(Long userId);

    List<MoveCarRequestVO> getSentRequests(Long userId);

    MoveCarRequestVO getRequestDetail(Long userId, Long requestId);
}
