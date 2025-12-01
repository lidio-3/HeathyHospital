package com.medical.system.mapper;

import com.medical.system.entity.Patient;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface PatientMapper {
    // 根据 userId 查询患者详情
    Patient selectByUserId(@Param("userId") Long userId);

    // ... 之前的代码 ...

    // 查询患者的病历列表
    @Select("SELECT mr.record_id, d.real_name AS doctorName, dept.dept_name AS deptName, " +
            "s.work_date AS visitDate, mr.symptom, mr.diagnosis, mr.create_time " +
            "FROM medical_record mr " +
            "JOIN doctor d ON mr.doctor_id = d.doctor_id " +
            "JOIN department dept ON d.dept_id = dept.dept_id " +
            "JOIN appointment a ON mr.apt_id = a.apt_id " +
            "JOIN schedule s ON a.schedule_id = s.schedule_id " +
            "WHERE mr.patient_id = #{patientId} " +
            "ORDER BY mr.create_time DESC")
    java.util.List<com.medical.system.vo.MedicalRecordVO> selectMedicalRecords(Long patientId);

    // 注册时自动创建患者档案
    @Insert("INSERT INTO patient (user_id, real_name, gender, age, phone) " +
            "VALUES (#{userId}, #{realName}, #{gender}, #{age}, #{phone})")
    int insertPatient(com.medical.system.entity.Patient patient);
}