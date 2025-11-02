package com.test.bigevent.controller;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.test.bigevent.config.WenxinApiConfig;
import com.test.bigevent.pojo.dto.ChatRequestDTO;
import com.test.bigevent.pojo.dto.WenxinRequestDTO;
import com.test.bigevent.pojo.dto.WenxinResponseDTO;
import com.test.bigevent.utils.ThreadLocalUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api")
public class ChatController {

    @Autowired
    private RestTemplate restTemplate;

    @Autowired
    private WenxinApiConfig wenxinApiConfig;

    @Autowired
    private ObjectMapper objectMapper;

    @PostMapping("/ask")
    public String askModel(@RequestBody ChatRequestDTO chatRequest) {
        System.out.println("========== /api/ask 请求开始 ==========");

        // 验证用户认证
        Map<String, Object> claims = ThreadLocalUtil.get();
        if (claims == null) {
            System.out.println("用户未认证");
            return "用户未认证，请先登录";
        }

        System.out.println("用户ID: " + claims.get("userId"));
        System.out.println("收到问题: " + chatRequest.toString());

        String userQuestion = chatRequest.getMessages().stream()
                .filter(m -> "user".equals(m.getRole()))
                .reduce((first, second) -> second) // Get the last user message
                .map(ChatRequestDTO.MessageDTO::getContent)
                .orElse("你好");

        String url = wenxinApiConfig.getUrl() + "?appId=" + wenxinApiConfig.getAppId() + "&secretKey=" + wenxinApiConfig.getSecretKey();

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        WenxinRequestDTO.Value value = new WenxinRequestDTO.Value(userQuestion);
        WenxinRequestDTO.Content content = new WenxinRequestDTO.Content("text", value);
        WenxinRequestDTO.Message message = new WenxinRequestDTO.Message(content);

        // For openId, generate a random one for now. In a real app, this should be tied to the logged-in user.
        String openId = "user_" + UUID.randomUUID().toString();

        // 创建知识库配置
        WenxinRequestDTO.Knowledge knowledge = new WenxinRequestDTO.Knowledge(true, 0.7, 3);

        // 创建请求对象，加入知识库配置
        WenxinRequestDTO wenxinRequest = new WenxinRequestDTO();
        wenxinRequest.setMessage(message);
        wenxinRequest.setSource(wenxinApiConfig.getClientId());
        wenxinRequest.setFrom("openapi");
        wenxinRequest.setOpenId(openId);
        wenxinRequest.setKnowledge(knowledge);
        // 如果需要连续对话，可以保存并复用threadId
        // wenxinRequest.setThreadId(savedThreadId);

        HttpEntity<WenxinRequestDTO> requestEntity = new HttpEntity<>(wenxinRequest, headers);

        try {
            WenxinResponseDTO response = restTemplate.postForObject(url, requestEntity, WenxinResponseDTO.class);

            System.out.println("文心 API 响应: " + response);

            if (response != null && response.getStatus() == 0 && response.getData() != null && !response.getData().getContent().isEmpty()) {
                WenxinResponseDTO.ContentItem firstContent = response.getData().getContent().get(0);
                Object data = firstContent.getData();
                String resultText;

                if (data instanceof String) {
                    resultText = (String) data;
                } else {
                    // It might be a map, let's use ObjectMapper to parse it
                    JsonNode dataNode = objectMapper.valueToTree(data);
                    if (dataNode.has("text")) {
                        resultText = dataNode.get("text").asText();
                    } else {
                        resultText = "无法解析的回复格式。";
                    }
                }
                
                // The response from Wenxin might be wrapped in markdown like "data": "###内容" or similar.
                // Or "data": "您好！..."
                // The frontend doesn't seem to handle markdown, so let's clean it up a bit if needed.
                // For now, just returning the raw text.
                System.out.println("模型返回内容：" + resultText);
                System.out.println("========== /api/ask 请求结束 ==========");
                return resultText;
            } else {
                String errorMessage = "调用文心模型失败";
                if (response != null) {
                    errorMessage += ": " + response.getMessage() + " (status: " + response.getStatus() + ")";
                }
                System.out.println(errorMessage);
                System.out.println("========== /api/ask 请求结束 ==========");
                return errorMessage;
            }
        } catch (Exception e) {
            System.out.println("[LOG] 模型调用异常: " + e.getMessage());
            e.printStackTrace();
            System.out.println("========== /api/ask 请求结束 ==========");
            return "模型调用失败：" + e.getMessage();
        }
    }
} 