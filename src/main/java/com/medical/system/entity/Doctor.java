package com.medical.system.entity;
import lombok.Data;

@Data
public class Doctor {
    private Long doctorId;
    private Long userId;
    private Integer deptId;
    private String realName;
    private String title;
}