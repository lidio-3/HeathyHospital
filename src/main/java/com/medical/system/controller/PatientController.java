package com.medical.system.controller;

import com.medical.system.common.Result;
import com.medical.system.entity.Patient;
import com.medical.system.service.PatientService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/patient")
public class PatientController {

    @Autowired
    private PatientService patientService;

    // 注意：如果你的 Controller 里没有注入 PatientMapper，请加上：
    @Autowired
    private com.medical.system.mapper.PatientMapper patientMapper;

    // 获取患者个人信息
    // URL: /api/patient/info?userId=2
    @GetMapping("/info")
    public Result<Patient> getInfo(@RequestParam Long userId) {
        Patient patient = patientService.getPatientInfo(userId);
        if (patient == null) {
            return Result.error("Patient records not found");
        }
        return Result.success(patient);
    }

    // GET /api/patient/records?userId=2
    @GetMapping("/records")
    public Result<java.util.List<com.medical.system.vo.MedicalRecordVO>> getMedicalRecords(@RequestParam Long userId) {
        // 1. 确认患者身份
        com.medical.system.entity.Patient p = patientService.getPatientInfo(userId);
        if (p == null) return Result.error("Unable to find patient information");

        // 2. 调用 Mapper 查询
        // 注意：这里需要去 PatientMapper 对应的 xml 或者 interface 里调用刚才写的 selectMedicalRecords
        // 如果你的 PatientService 没有暴露 Mapper，可以直接注入 PatientMapper 使用，或者在 Service 加个方法
        // 这里为了简单，假设你已经把 Mapper 注入进来了，或者加了 Service 方法
        return Result.success(patientMapper.selectMedicalRecords(p.getPatientId()));
    }




}