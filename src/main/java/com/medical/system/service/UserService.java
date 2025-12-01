package com.medical.system.service;

import com.medical.system.dto.RegisterDTO;
import com.medical.system.entity.Patient;
import com.medical.system.entity.User;
import com.medical.system.mapper.PatientMapper;
import com.medical.system.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private PatientMapper patientMapper;

    /**
     * 登录业务逻辑 (漏洞演示版)
     */
    public User login(String username, String password) {
        // 1. 调用刚才写的漏洞 SQL
        // 如果注入成功 (比如 admin' #)，数据库会忽略密码检查直接返回用户
        User user = userMapper.loginQuery(username, password);

        // 2. 检查用户是否存在
        if (user == null) {
            throw new RuntimeException("Account or password error");
        }

        // 3. 检查账号状态
        if (user.getStatus() != null && user.getStatus() == 0) {
            throw new RuntimeException("Account has been disabled");
        }

        // 【关键】这里不再进行 user.getPassword().equals(password) 的校验
        // 因为我们在 SQL 里已经“以为”校验过了

        return user;
    }

    /**
     * 注册业务逻辑 (保持不变)
     */
    @Transactional(rollbackFor = Exception.class)
    public void register(RegisterDTO dto) {
        User exist = userMapper.findByUsername(dto.getUsername());
        if (exist != null) {
            throw new RuntimeException("username '" + dto.getUsername() + "' has been occupied");
        }

        User user = new User();
        user.setUsername(dto.getUsername());
        user.setPassword(dto.getPassword());
        user.setRole("PATIENT");
        user.setStatus(1);

        userMapper.insertUser(user);

        Patient patient = new Patient();
        patient.setUserId(user.getUserId());
        patient.setRealName(dto.getRealName());
        patient.setGender(dto.getGender());
        patient.setAge(dto.getAge());
        patient.setPhone(dto.getPhone());

        patientMapper.insertPatient(patient);
    }
}