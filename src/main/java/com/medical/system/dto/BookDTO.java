package com.medical.system.dto;

import lombok.Data;

@Data
public class BookDTO {
    private Long userId;     // 谁预约 (登录用户的ID)
    private Long scheduleId; // 预约哪个班次
}