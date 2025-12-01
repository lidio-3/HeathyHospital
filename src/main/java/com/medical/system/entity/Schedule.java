package com.medical.system.entity;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalTime;

@Data
public class Schedule {
    private Long scheduleId;
    private Long doctorId;
    private LocalDate workDate; // 对应数据库 Date
    private LocalTime startTime; // 对应数据库 Time
    private LocalTime endTime;
    private Integer maxAppointments;
    private Integer currentAppointments;
    private Integer status; // 1正常
}