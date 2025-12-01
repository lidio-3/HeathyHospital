package com.medical.system.controller;

import com.medical.system.common.Result;
import com.medical.system.dto.BookDTO;
import com.medical.system.mapper.AppointmentMapper;
import com.medical.system.service.AppointmentService;
import com.medical.system.service.PatientService;
import com.medical.system.vo.AppointmentVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/appt")
public class AppointmentController {

    @Autowired
    private AppointmentMapper appointmentMapper;

    @Autowired
    private AppointmentService appointmentService;

    @Autowired
    private PatientService patientService;

    // 【新接口】智能导诊推荐
    // GET /api/appt/recommend?symptom=眼睛疼
    @GetMapping("/recommend")
    public Result<List<Map<String, Object>>> recommend(@RequestParam String symptom) {
        List<Map<String, Object>> list;

        if (symptom == null || symptom.trim().isEmpty()) {
            // 如果没填症状，返回所有近期排班
            list = appointmentMapper.selectAllActiveSchedules();
        } else {
            // 根据症状匹配
            list = appointmentMapper.recommendDoctors(symptom);
            // 如果没匹配到（比如输入了乱码），也返回所有列表作为兜底
            if (list.isEmpty()) {
                list = appointmentMapper.selectAllActiveSchedules();
            }
        }
        return Result.success(list);
    }

    // --- 下面是之前的接口，保持不变 ---

    @PostMapping("/book")
    public Result<String> bookAppointment(@RequestBody BookDTO bookDTO) {
        try {
            appointmentService.bookAppointment(bookDTO.getUserId(), bookDTO.getScheduleId());
            return Result.success("Appointment successful！");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/my-list")
    public Result<List<AppointmentVO>> getMyAppointments(@RequestParam Long userId) {
        com.medical.system.entity.Patient p = patientService.getPatientInfo(userId);
        if (p == null) return Result.error("Patient information does not exist");
        return Result.success(appointmentMapper.selectHistoryByPatientId(p.getPatientId()));
    }

    @PostMapping("/cancel")
    public Result<String> cancelAppointment(@RequestParam Long aptId) {
        // 这里简单处理，实际应放入Service事务
        int rows = appointmentMapper.cancelAppointment(aptId);
        if (rows > 0) {
            appointmentMapper.decreaseAppointmentCount(aptId);
            return Result.success("Cancelled successfully");
        }
        return Result.error("Cancel failed");
    }
}