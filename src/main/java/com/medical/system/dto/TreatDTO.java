package com.medical.system.dto;

import lombok.Data;

@Data
public class TreatDTO {
    private Long userId; // 医生ID
    private Long aptId;
    private Long patientId;
    private String symptom;
    private String diagnosis;
    private String medication;       // 新增：药品
    private String usageInstruction;
}
