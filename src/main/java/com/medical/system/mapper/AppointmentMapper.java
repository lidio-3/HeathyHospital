package com.medical.system.mapper;

import com.medical.system.entity.Department;
import com.medical.system.entity.Schedule;
import org.apache.ibatis.annotations.*;

import java.util.List;
import java.util.Map;

@Mapper
public interface AppointmentMapper {

    // --- 旧功能保留 ---
    @Select("SELECT * FROM department")
    List<Department> selectAllDepartments();

    @Select("SELECT * FROM schedule WHERE schedule_id = #{scheduleId}")
    Schedule selectScheduleById(Long scheduleId);

    @Update("UPDATE schedule SET current_appointments = current_appointments + 1 WHERE schedule_id = #{scheduleId} AND current_appointments < max_appointments")
    int increaseAppointmentCount(Long scheduleId);

    @Insert("INSERT INTO appointment (patient_id, doctor_id, schedule_id, status) VALUES (#{patientId}, #{doctorId}, #{scheduleId}, 0)")
    int insertAppointment(@Param("patientId") Long patientId, @Param("doctorId") Long doctorId, @Param("scheduleId") Long scheduleId);

    @Select("SELECT a.apt_id, d.real_name AS doctorName, dept.dept_name AS deptName, s.work_date, s.start_time, a.status, a.create_time FROM appointment a JOIN doctor d ON a.doctor_id = d.doctor_id JOIN department dept ON d.dept_id = dept.dept_id JOIN schedule s ON a.schedule_id = s.schedule_id WHERE a.patient_id = #{patientId} ORDER BY a.create_time DESC")
    List<com.medical.system.vo.AppointmentVO> selectHistoryByPatientId(Long patientId);

    @Update("UPDATE appointment SET status = 2 WHERE apt_id = #{aptId} AND status = 0")
    int cancelAppointment(Long aptId);

    @Update("UPDATE schedule SET current_appointments = current_appointments - 1 WHERE schedule_id = (SELECT schedule_id FROM appointment WHERE apt_id = #{aptId})")
    int decreaseAppointmentCount(Long aptId);


    // --- 【新功能】 智能推荐核心查询 ---

    // 逻辑：用户输入 "我眼睛疼" -> SQL 匹配 keywords 包含 '眼' 的科室 -> 关联查询出该科室有排班的医生
    // 注意：MySQL 中 FIND_IN_SET 比较简单，但模糊匹配句子需要特殊写法。
    // 这里使用简化的逻辑：如果科室的 keywords (如 "眼,视力") 出现在用户输入中，或者用户输入出现在 keywords 中
    // 修改后的智能推荐查询
    @Select("SELECT s.schedule_id, s.work_date, s.start_time, s.end_time, " +
            "d.real_name AS doctorName, d.title, dept.dept_name " +
            "FROM schedule s " +
            "JOIN doctor d ON s.doctor_id = d.doctor_id " +
            "JOIN department dept ON d.dept_id = dept.dept_id " +
            "WHERE s.status = 1 " +
            "AND s.work_date >= CURDATE() " +
            "AND (" +
            "   dept.keywords LIKE CONCAT('%', #{symptom}, '%') " +  // 1. 症状是关键词的一部分 (如输入"感冒")
            "   OR #{symptom} LIKE CONCAT('%', dept.keywords, '%') " + // 2. 【新增】关键词在症状里 (如DB有"眼", 输入"眼睛疼")
            "   OR #{symptom} LIKE CONCAT('%', dept.dept_name, '%') " + // 3. 症状包含科室名 (如"去眼科")
            "   OR #{symptom} LIKE CONCAT('%', SUBSTR(dept.dept_name, 1, 1), '%') " + // 4. 【新增大招】症状包含科室首字 (如"眼"科 -> 匹配"眼睛")
            ") " +
            "ORDER BY s.work_date ASC")
    List<Map<String, Object>> recommendDoctors(@Param("symptom") String symptom);


    // 兜底查询：如果匹配不到，就查所有有排班的医生
    @Select("SELECT s.schedule_id, s.work_date, s.start_time, s.end_time, " +
            "d.real_name AS doctorName, d.title, dept.dept_name " +
            "FROM schedule s " +
            "JOIN doctor d ON s.doctor_id = d.doctor_id " +
            "JOIN department dept ON d.dept_id = dept.dept_id " +
            "WHERE s.status = 1 AND s.work_date >= CURDATE() " +
            "ORDER BY s.work_date ASC LIMIT 20")
    List<Map<String, Object>> selectAllActiveSchedules();
}