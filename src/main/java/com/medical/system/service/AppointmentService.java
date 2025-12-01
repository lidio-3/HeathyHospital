package com.medical.system.service;

import com.medical.system.entity.Patient;
import com.medical.system.entity.Schedule;
import com.medical.system.mapper.AppointmentMapper;
import com.medical.system.mapper.PatientMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AppointmentService {

    @Autowired
    private AppointmentMapper appointmentMapper;

    @Autowired
    private PatientMapper patientMapper;

    /**
     * 执行预约操作
     */
    @Transactional // 开启事务，保证原子性
    public void bookAppointment(Long userId, Long scheduleId) {
        // 1. 确认患者身份
        Patient patient = patientMapper.selectByUserId(userId);
        if (patient == null) {
            throw new RuntimeException("Patient records not found, please complete your personal information first.");
        }

        // 2. 确认排班信息 (获取 doctorId)
        Schedule schedule = appointmentMapper.selectScheduleById(scheduleId);
        if (schedule == null) {
            throw new RuntimeException("The schedule does not exist.");
        }

        // 3. 【关键】尝试扣减库存 (利用数据库行锁防止超卖)
        int rows = appointmentMapper.increaseAppointmentCount(scheduleId);
        if (rows == 0) {
            throw new RuntimeException("Appointment failed: The number of slots is full or the scheduling has stopped.");
        }

        // 4. 插入预约记录
        appointmentMapper.insertAppointment(patient.getPatientId(), schedule.getDoctorId(), scheduleId);

        // 如果上面任何一步报错，事务会自动回滚，库存会恢复
    }
}