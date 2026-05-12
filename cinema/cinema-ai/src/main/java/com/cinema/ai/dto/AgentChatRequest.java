// com.cinema.ai.dto.AgentChatRequest.java
package com.cinema.ai.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AgentChatRequest {
    @NotBlank(message = "sessionId 不能为空")
    private String sessionId;   // 会话 ID
    
    @NotBlank(message = "message 不能为空")
    private String message;     // 用户消息
}