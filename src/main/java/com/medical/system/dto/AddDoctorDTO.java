package com.medical.system.dto;
import lombok.Data;

@Data
public class AddDoctorDTO {
    // 账号信息
    private String username;
    private String password;
    // 医生详情
    private String realName;
    private Integer deptId; // 所属科室ID
    private String title;   // 职称
}