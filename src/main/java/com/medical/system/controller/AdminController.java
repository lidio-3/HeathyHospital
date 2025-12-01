package com.medical.system.controller;

import com.medical.system.common.Result;
import com.medical.system.dto.AddDoctorDTO;
import com.medical.system.dto.BatchScheduleDTO;
import com.medical.system.entity.User;
import com.medical.system.mapper.AdminMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    @Autowired
    private AdminMapper adminMapper;

    // ================= 用户/医生管理 =================

    @GetMapping("/users")
    public Result<PageInfo<Map<String, Object>>> getUserList(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String keyword) {

        // 1. 开启分页 (这一行必须在查询代码的紧邻上方)
        PageHelper.startPage(pageNum, pageSize);

        // 2. 执行查询 (Mapper 会自动被 PageHelper 拦截，生成 LIMIT 语句)
        List<Map<String, Object>> list = adminMapper.selectUsersByPage(keyword);

        // 3. 封装分页结果 (包含总页数、总条数等信息)
        PageInfo<Map<String, Object>> pageInfo = new PageInfo<>(list);

        return Result.success(pageInfo);
    }

    // 禁用/启用账号
    @PostMapping("/status")
    public Result<String> updateStatus(@RequestParam Long userId, @RequestParam Integer status) {
        adminMapper.updateUserStatus(userId, status);
        return Result.success(status == 1 ? "Enabled" : "Disabled");
    }

    // 重置密码
    @PostMapping("/reset-pwd")
    public Result<String> resetPwd(@RequestParam Long userId) {
        adminMapper.resetPassword(userId, "123456"); // 默认重置为 123456
        return Result.success("Password has been reset: 123456");
    }

    // 新增医生 (事务：同时写 user 和 doctor 表)
    @PostMapping("/add-doctor")
    @Transactional
    public Result<String> addDoctor(@RequestBody AddDoctorDTO dto) {
        // 1. 创建 User 对象
        User user = new User();
        user.setUsername(dto.getUsername());
        user.setPassword(dto.getPassword());

        // 2. 插入 User 表
        try {
            adminMapper.insertUser(user); // ID 会回填到 user.userId
        } catch (Exception e) {
            return Result.error("Username already exists");
        }

        // 3. 插入 Doctor 表
        adminMapper.insertDoctor(user.getUserId(), dto.getDeptId(), dto.getRealName(), dto.getTitle());

        return Result.success("Doctor created successfully");
    }

    // 获取科室列表 (给前端下拉框用)
    @GetMapping("/depts")
    public Result<?> getDepts() {
        return Result.success(adminMapper.selectDepartments());
    }

    // ================= 排班管理 =================

    // 获取医生简单列表 (给排班下拉框用)
    @GetMapping("/simple-doctors")
    public Result<?> getSimpleDoctors() {
        return Result.success(adminMapper.selectAllDoctors());
    }

    // 批量生成排班 (核心算法)
    @PostMapping("/schedule/batch")
    @Transactional
    public Result<String> batchSchedule(@RequestBody BatchScheduleDTO dto) {
        // 计算一共多少天
        long days = ChronoUnit.DAYS.between(dto.getStartDate(), dto.getEndDate());
        if (days < 0) return Result.error("The end date must be greater than the start date.");

        LocalTime start = "AM".equals(dto.getTimeSlot()) ? LocalTime.of(8, 30) : LocalTime.of(14, 0);
        LocalTime end = "AM".equals(dto.getTimeSlot()) ? LocalTime.of(11, 30) : LocalTime.of(17, 0);

        int count = 0;
        // 循环每一天插入数据
        for (int i = 0; i <= days; i++) {
            Map<String, Object> params = new HashMap<>();
            params.put("doctorId", dto.getDoctorId());
            params.put("workDate", dto.getStartDate().plusDays(i));
            params.put("startTime", start);
            params.put("endTime", end);
            params.put("maxCount", dto.getMaxCount());

            try {
                adminMapper.insertSchedule(params);
                count++;
            } catch (Exception e) {
                // 忽略重复排班错误，继续下一天
            }
        }
        return Result.success("Successfully generated " + count + " scheduling records");
    }
}