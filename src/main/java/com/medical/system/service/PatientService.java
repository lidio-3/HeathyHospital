package com.medical.system.service;

import com.medical.system.entity.Patient;
import com.medical.system.mapper.PatientMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class PatientService {

    @Autowired
    private PatientMapper patientMapper;

    public Patient getPatientInfo(Long userId) {
        return patientMapper.selectByUserId(userId);
    }
}