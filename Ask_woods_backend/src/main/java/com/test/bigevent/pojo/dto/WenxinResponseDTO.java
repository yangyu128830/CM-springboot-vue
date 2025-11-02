package com.test.bigevent.pojo.dto;

import lombok.Data;
import java.util.List;

@Data
public class WenxinResponseDTO {
    private int status;
    private String message;
    private String logid;
    private ResponseData data;

    @Data
    public static class ResponseData {
        private List<ContentItem> content;
        private String threadId;
        private String msgId;
    }

    @Data
    public static class ContentItem {
        private String dataType;
        private Object data; // Can be a string or a map, using Object for flexibility
    }
} 