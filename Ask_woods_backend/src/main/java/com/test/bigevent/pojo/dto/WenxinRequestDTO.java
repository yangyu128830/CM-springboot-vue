package com.test.bigevent.pojo.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class WenxinRequestDTO {
    private Message message;
    private String source;
    private String from;
    @JsonProperty("openId")
    private String openId;
    private String threadId;
    @JsonProperty("knowledge")
    private Knowledge knowledge;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Message {
        private Content content;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Content {
        private String type;
        private Value value;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Value {
        private String showText;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Knowledge {
        private Boolean enable = true;
        private Double threshold = 0.7;
        private Integer topK = 3;
    }
} 