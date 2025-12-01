package com.medical.system.entity;

import lombok.Data;

@Data
public class Patient {
    private Long patientId;
    private Long userId;
    private String realName;
    private String gender; // M/F
    private Integer age;
    private String phone;
    private String idCard;
}