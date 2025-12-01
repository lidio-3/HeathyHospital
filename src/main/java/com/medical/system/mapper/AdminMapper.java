package com.medical.system.mapper;

import com.medical.system.entity.Department;
import com.medical.system.entity.User;
import org.apache.ibatis.annotations.*;

import java.util.List;
import java.util.Map;

@Mapper
public interface AdminMapper {

    // 改用 @Select("<script>...</script>") 来支持动态 SQL
    @Select("<script>" +
            "SELECT u.user_id, u.username, u.role, u.status, u.create_time, d.real_name, d.title " +
            "FROM sys_user u " +
            "LEFT JOIN doctor d ON u.user_id = d.user_id " +
            "WHERE u.role != 'ADMIN' " +
            "<if test='keyword != null and keyword != \"\"'>" +
            "  AND (u.username LIKE CONCAT('%', #{keyword}, '%') OR d.real_name LIKE CONCAT('%', #{keyword}, '%')) " +
            "</if>" +
            "ORDER BY u.create_time DESC" +
            "</script>")
    List<Map<String, Object>> selectUsersByPage(@Param("keyword") String keyword);

    // 2. 账号管理
    @Update("UPDATE sys_user SET status = #{status} WHERE user_id = #{userId}")
    int updateUserStatus(@Param("userId") Long userId, @Param("status") Integer status);

    @Update("UPDATE sys_user SET password = #{newPwd} WHERE user_id = #{userId}")
    int resetPassword(@Param("userId") Long userId, @Param("newPwd") String newPwd);

    // 3. 新增医生 - 步骤1: 插入用户表 (返回自增ID)
    @Insert("INSERT INTO sys_user (username, password, role, status) VALUES (#{username}, #{password}, 'DOCTOR', 1)")
    @Options(useGeneratedKeys = true, keyProperty = "userId")
    int insertUser(User user);

    // 4. 新增医生 - 步骤2: 插入医生表
    @Insert("INSERT INTO doctor (user_id, dept_id, real_name, title) VALUES (#{userId}, #{deptId}, #{realName}, #{title})")
    int insertDoctor(@Param("userId") Long userId, @Param("deptId") Integer deptId,
                     @Param("realName") String realName, @Param("title") String title);

    // 5. 批量排班
    @Insert("INSERT INTO schedule (doctor_id, work_date, start_time, end_time, max_appointments, status) " +
            "VALUES (#{doctorId}, #{workDate}, #{startTime}, #{endTime}, #{maxCount}, 1)")
    int insertSchedule(Map<String, Object> params);

    // 辅助：查所有科室 (复用之前的 Department 实体)
    @Select("SELECT * FROM department")
    List<Department> selectDepartments();

    // 辅助：查所有医生 (用于排班下拉框)
    @Select("SELECT doctor_id, real_name FROM doctor")
    List<Map<String, Object>> selectAllDoctors();
}