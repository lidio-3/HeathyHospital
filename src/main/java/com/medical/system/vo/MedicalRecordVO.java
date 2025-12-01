package com.medical.system.vo;

import lombok.Data;
import java.time.LocalDateTime;
import java.time.LocalDate;

@Data
public class MedicalRecordVO {
    private Long recordId;
    private String doctorName;   // 医生姓名
    private String deptName;     // 科室
    private LocalDate visitDate; // 就诊日期 (从 schedule 表获取)
    private String symptom;      // 症状
    private String diagnosis;    // 诊断结果
    private LocalDateTime createTime; // 记录创建时间
}