package com.test.bigevent.service;

public interface AuditLogService {
    void record(String operatorId, String action, String targetType, String targetId, String detail);
}


