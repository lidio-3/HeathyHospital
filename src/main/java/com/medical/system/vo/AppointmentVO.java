package com.medical.system.vo;

import lombok.Data;
import java.time.LocalDateTime;
import java.time.LocalDate;
import java.time.LocalTime;

@Data
public class AppointmentVO {
    private Long aptId;
    private String doctorName;      // 医生姓名
    private String deptName;        // 科室名称
    private LocalDate workDate;     // 就诊日期
    private LocalTime startTime;    // 开始时间
    private Integer status;         // 0:已预约 1:已完成 2:已取消
    private LocalDateTime createTime; // 下单时间
}