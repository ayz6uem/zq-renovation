package com.zq.renovation.controller;

import com.zq.renovation.common.enums.MessageType;
import com.zq.renovation.common.result.Result;
import com.zq.renovation.entity.ProjectMessage;
import com.zq.renovation.service.MessageService;
import com.zq.renovation.service.security.SecurityUtil;
import jakarta.validation.Valid;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/projects/{projectId}/messages")
@RequiredArgsConstructor
public class MessageController {

    private final MessageService messageService;

    @GetMapping
    public Result<List<ProjectMessage>> getMessages(@PathVariable Long projectId) {
        List<ProjectMessage> messages = messageService.getMessagesByProject(projectId);
        return Result.success(messages);
    }

    @PostMapping
    public Result<ProjectMessage> sendMessage(
            @PathVariable Long projectId,
            @Valid @RequestBody SendMessageRequest request
    ) {
        Long senderId = SecurityUtil.getCurrentUserId();
        ProjectMessage message = messageService.sendMessage(
                projectId,
                senderId,
                request.getContent(),
                request.getImages(),
                request.getType()
        );
        return Result.success("消息发送成功", message);
    }

    @Data
    public static class SendMessageRequest {
        private String content;
        private List<String> images;
        private MessageType type;
    }
}
