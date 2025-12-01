package com.medical.system.controller;

import com.medical.system.common.Result;
import com.medical.system.dto.TreatDTO;
import com.medical.system.entity.MedicalRecord;
import com.medical.system.mapper.DoctorMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/doctor")
public class DoctorController {

    @Autowired
    private DoctorMapper doctorMapper;

    @Autowired
    private com.medical.system.mapper.PatientMapper patientMapper;

    // 1. 获取待诊患者列表
    @GetMapping("/pending-list")
    public Result<List<Map<String, Object>>> getPendingList(@RequestParam Long userId) {
        // 先转换身份: userId -> doctorId
        Long doctorId = doctorMapper.getDoctorIdByUserId(userId);
        if (doctorId == null) return Result.error("It's not doctor account");

        return Result.success(doctorMapper.selectPendingAppointments(doctorId));
    }

    // 2. 提交诊断 (接诊)
    @PostMapping("/treat-v2")
    @Transactional
    public Result<String> treatPatientV2(@RequestBody TreatDTO dto) {
        // 1. 获取 ID
        Long doctorId = doctorMapper.getDoctorIdByUserId(dto.getUserId());

        // 2. 存病历 (MedicalRecord)
        MedicalRecord record = new MedicalRecord();
        record.setAptId(dto.getAptId());
        record.setPatientId(dto.getPatientId());
        record.setDoctorId(doctorId);
        record.setSymptom(dto.getSymptom());
        record.setDiagnosis(dto.getDiagnosis());
        doctorMapper.insertMedicalRecord(record);

        // 3. 存处方 (Prescription) - 如果医生开了药
        if (dto.getMedication() != null && !dto.getMedication().isEmpty()) {
            com.medical.system.entity.Prescription pres = new com.medical.system.entity.Prescription();
            pres.setAptId(dto.getAptId());
            pres.setMedication(dto.getMedication());
            pres.setUsageInstruction(dto.getUsageInstruction());
            doctorMapper.insertPrescription(pres);
        }

        // 4. 改预约状态
        doctorMapper.updateAppointmentStatusToFinished(dto.getAptId());

        return Result.success("Treatment and prescription issuance completed");
    }

    // 【新增】获取我看过的患者列表
    @GetMapping("/my-patients")
    public Result<List<Map<String, Object>>> getMyPatients(@RequestParam Long userId) {
        Long doctorId = doctorMapper.getDoctorIdByUserId(userId);
        return Result.success(doctorMapper.selectTreatedPatients(doctorId));
    }

    // GET /api/doctor/patient-records?patientId=5
    @GetMapping("/patient-records")
    public Result<List<com.medical.system.vo.MedicalRecordVO>> getPatientRecords(@RequestParam Long patientId) {
        // 直接调用 PatientMapper 的查询方法
        return Result.success(patientMapper.selectMedicalRecords(patientId));
    }
}