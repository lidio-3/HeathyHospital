package com.medical.system.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class MedicalRecord {
    private Long recordId;
    private Long aptId;      // 关联预约ID
    private Long patientId;
    private Long doctorId;
    private String symptom;  // 症状
    private String diagnosis;// 诊断
    private LocalDateTime createTime;
}