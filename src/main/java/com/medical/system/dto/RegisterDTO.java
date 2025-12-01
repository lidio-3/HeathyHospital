package com.medical.system.dto;

import lombok.Data;

@Data
public class RegisterDTO {
    // 账号信息
    private String username;
    private String password;

    // 档案信息
    private String realName;
    private String gender; // M 或 F
    private Integer age;
    private String phone;
}