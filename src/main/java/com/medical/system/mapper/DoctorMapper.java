package com.medical.system.mapper;

import com.medical.system.entity.MedicalRecord;
import org.apache.ibatis.annotations.*;
import java.util.List;
import java.util.Map; // 使用Map临时接收关联查询结果，省去写新VO

@Mapper
public interface DoctorMapper {

    // 1. 查询该医生名下的“待就诊”列表 (Status=0)
    // 关联 patient 表获取姓名、性别、年龄
    @Select("SELECT a.apt_id, a.schedule_id, s.start_time, p.real_name, p.gender, p.age, p.patient_id " +
            "FROM appointment a " +
            "JOIN patient p ON a.patient_id = p.patient_id " +
            "JOIN schedule s ON a.schedule_id = s.schedule_id " +
            "WHERE a.doctor_id = #{doctorId} AND a.status = 0 " +
            "ORDER BY s.start_time ASC")
    List<Map<String, Object>> selectPendingAppointments(Long doctorId);

    // 2. 写入病历
    @Insert("INSERT INTO medical_record (apt_id, patient_id, doctor_id, symptom, diagnosis) " +
            "VALUES (#{aptId}, #{patientId}, #{doctorId}, #{symptom}, #{diagnosis})")
    int insertMedicalRecord(MedicalRecord record);

    // 3. 更新预约状态为“已完成”(1)
    @Update("UPDATE appointment SET status = 1 WHERE apt_id = #{aptId}")
    int updateAppointmentStatusToFinished(Long aptId);

    // 4. 根据 userId 查 doctorId (登录时只知道userId)
    @Select("SELECT doctor_id FROM doctor WHERE user_id = #{userId}")
    Long getDoctorIdByUserId(Long userId);

    // 【新增】医生查看自己接诊过的患者列表 (去重)
    @Select("SELECT DISTINCT p.patient_id, p.real_name, p.gender, p.age, p.phone " +
            "FROM appointment a " +
            "JOIN patient p ON a.patient_id = p.patient_id " +
            "WHERE a.doctor_id = #{doctorId} AND a.status = 1") // 1表示已完成
    List<java.util.Map<String, Object>> selectTreatedPatients(Long doctorId);

    // 【新增】插入处方
    @Insert("INSERT INTO prescription (apt_id, medication, usage_instruction) " +
            "VALUES (#{aptId}, #{medication}, #{usageInstruction})")
    int insertPrescription(com.medical.system.entity.Prescription prescription);
}