package com.test.bigevent.pojo.dto;

import lombok.Data;
import java.util.List;

@Data
public class ChatRequestDTO {
    private String model;
    private List<MessageDTO> messages;

    @Data
    public static class MessageDTO {
        private String role;
        private String content;
    }
} 