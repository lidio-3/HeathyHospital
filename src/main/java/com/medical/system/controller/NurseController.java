package com.medical.system.controller;

import com.medical.system.common.Result;
import com.medical.system.mapper.NurseMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/nurse")
public class NurseController {

    @Autowired
    private NurseMapper nurseMapper;

    // 获取待发药列表
    @GetMapping("/tasks")
    public Result<List<Map<String, Object>>> getTasks(@RequestParam Long userId) {
        // 传入当前登录护士的 userId，让 SQL 去查她的科室
        return Result.success(nurseMapper.selectPendingPrescriptions(userId));
    }

    // 确认发药
    @PostMapping("/finish")
    public Result<String> finishTask(@RequestParam Long presId) {
        nurseMapper.finishPrescription(presId);
        return Result.success("Prescription is finished");
    }
}