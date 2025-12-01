package com.medical.system.entity;
import lombok.Data;

@Data
public class Prescription {
    private Long presId;
    private Long aptId;
    private String medication; // 药品
    private String usageInstruction;
    private Integer status;
}