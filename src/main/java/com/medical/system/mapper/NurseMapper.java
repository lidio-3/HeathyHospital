package com.medical.system.mapper;
import org.apache.ibatis.annotations.*;
import java.util.List;
import java.util.Map;

@Mapper
public interface NurseMapper {

    // 1. 根据 userId 查 nurseId
    @Select("SELECT nurse_id FROM nurse WHERE user_id = #{userId}")
    Long getNurseIdByUserId(Long userId);

    // 2. 护士查看发药列表 (核心需求：只能看名字和药，看不到病情)
    // 逻辑：查询该护士所在科室的、未发药(status=0)的记录
    // 这里为了演示简单，暂不卡科室，直接查所有未发药的
    @Select("SELECT pr.pres_id, p.real_name, pr.medication, pr.usage_instruction " +
            "FROM prescription pr " +
            "JOIN appointment a ON pr.apt_id = a.apt_id " +
            "JOIN patient p ON a.patient_id = p.patient_id " +
            "JOIN doctor d ON a.doctor_id = d.doctor_id " + // 关联医生表拿到医生的科室
            "WHERE pr.status = 0 " +
            "AND d.dept_id = (SELECT dept_id FROM nurse WHERE user_id = #{nurseUserId})") // 筛选条件：医生的科室 = 当前护士的科室
    List<Map<String, Object>> selectPendingPrescriptions(@Param("nurseUserId") Long nurseUserId);

    // 3. 确认发药
    @Update("UPDATE prescription SET status = 1 WHERE pres_id = #{presId}")
    int finishPrescription(Long presId);
}