package com.test.bigevent.service.impl;

import com.test.bigevent.pojo.entity.AuditLog;
import com.test.bigevent.repository.AuditLogRepository;
import com.test.bigevent.service.AuditLogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.sql.Timestamp;

@Service
public class AuditLogServiceImpl implements AuditLogService {

    @Autowired
    private AuditLogRepository repository;

    @Override
    public void record(String operatorId, String action, String targetType, String targetId, String detail) {
        AuditLog log = new AuditLog();
        log.setOperatorId(operatorId);
        log.setAction(action);
        log.setTargetType(targetType);
        log.setTargetId(targetId);
        log.setDetail(detail);
        log.setCreatedAt(new Timestamp(System.currentTimeMillis()));
        repository.save(log);
    }
}


