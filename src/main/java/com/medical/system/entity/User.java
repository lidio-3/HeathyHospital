package com.medical.system.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class User {
    private Long userId;
    private String username;
    private String password;
    private String role; // PATIENT, DOCTOR, NURSE, ADMIN
    private Integer status; // 【确保有这个字段】 1正常 0禁用
    private LocalDateTime createTime;
}