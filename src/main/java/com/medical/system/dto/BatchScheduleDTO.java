package com.medical.system.dto;
import lombok.Data;
import java.time.LocalDate;

@Data
public class BatchScheduleDTO {
    private Long doctorId;
    private LocalDate startDate; // 开始日期
    private LocalDate endDate;   // 结束日期
    private String timeSlot;     // "AM" (上午) 或 "PM" (下午)
    private Integer maxCount;    // 号源数量
}