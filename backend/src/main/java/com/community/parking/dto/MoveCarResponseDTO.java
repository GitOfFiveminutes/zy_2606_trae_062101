package com.community.parking.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class MoveCarResponseDTO {

    @NotBlank(message = "响应状态不能为空")
    private String responseStatus;

    private String responseRemark;
}
