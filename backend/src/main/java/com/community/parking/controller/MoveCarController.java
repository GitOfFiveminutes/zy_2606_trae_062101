package com.community.parking.controller;

import com.community.parking.common.Result;
import com.community.parking.dto.MoveCarRequestDTO;
import com.community.parking.dto.MoveCarResponseDTO;
import com.community.parking.service.MoveCarService;
import com.community.parking.util.UserContext;
import com.community.parking.vo.MoveCarRequestVO;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/move")
public class MoveCarController {

    @Autowired
    private MoveCarService moveCarService;

    @PostMapping("/request")
    public Result<MoveCarRequestVO> createRequest(@RequestBody MoveCarRequestDTO dto) {
        Long userId = null;
        try {
            userId = UserContext.getUserId();
        } catch (Exception ignored) {
        }
        MoveCarRequestVO vo = moveCarService.createRequest(dto, userId);
        return Result.success(vo);
    }

    @PostMapping("/respond/{id}")
    public Result<MoveCarRequestVO> respondToRequest(@PathVariable Long id,
                                                     @Valid @RequestBody MoveCarResponseDTO dto) {
        Long userId = UserContext.getUserId();
        MoveCarRequestVO vo = moveCarService.respondToRequest(userId, id, dto);
        return Result.success(vo);
    }

    @GetMapping("/received")
    public Result<List<MoveCarRequestVO>> getReceivedRequests() {
        Long userId = UserContext.getUserId();
        List<MoveCarRequestVO> requests = moveCarService.getReceivedRequests(userId);
        return Result.success(requests);
    }

    @GetMapping("/sent")
    public Result<List<MoveCarRequestVO>> getSentRequests() {
        Long userId = UserContext.getUserId();
        List<MoveCarRequestVO> requests = moveCarService.getSentRequests(userId);
        return Result.success(requests);
    }

    @GetMapping("/{id}")
    public Result<MoveCarRequestVO> getRequestDetail(@PathVariable Long id) {
        Long userId = UserContext.getUserId();
        MoveCarRequestVO vo = moveCarService.getRequestDetail(userId, id);
        return Result.success(vo);
    }
}
