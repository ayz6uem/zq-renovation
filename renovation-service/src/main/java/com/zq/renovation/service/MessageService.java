package com.zq.renovation.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.zq.renovation.common.enums.MessageType;
import com.zq.renovation.common.util.JsonUtil;
import com.zq.renovation.dao.mapper.ProjectMessageMapper;
import com.zq.renovation.entity.ProjectMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class MessageService {

    private final ProjectMessageMapper messageMapper;
    private final SimpMessagingTemplate messagingTemplate;

    @Transactional
    public ProjectMessage sendMessage(
            Long projectId,
            Long senderId,
            String content,
            List<String> images,
            MessageType type
    ) {
        ProjectMessage message = new ProjectMessage();
        message.setProjectId(projectId);
        message.setSenderId(senderId);
        message.setContent(content);
        message.setImages(images != null ? JsonUtil.toJson(images) : null);
        message.setType(type != null ? type : MessageType.GENERAL);

        messageMapper.insert(message);

        try {
            messagingTemplate.convertAndSend(
                    "/topic/projects/" + projectId,
                    Map.of(
                            "id", message.getId(),
                            "projectId", message.getProjectId(),
                            "senderId", message.getSenderId(),
                            "content", message.getContent(),
                            "images", images,
                            "type", message.getType(),
                            "createdAt", message.getCreatedAt()
                    )
            );
            log.info("WebSocket 消息已推送至项目: {}", projectId);
        } catch (Exception e) {
            log.warn("WebSocket 消息推送失败: {}", e.getMessage());
        }

        return message;
    }

    public List<ProjectMessage> getMessagesByProject(Long projectId) {
        return messageMapper.selectList(
                new LambdaQueryWrapper<ProjectMessage>()
                        .eq(ProjectMessage::getProjectId, projectId)
                        .orderByAsc(ProjectMessage::getCreatedAt)
        );
    }

    public void pushProgressUpdate(Long projectId, Long phaseId, String phaseName, Integer progress) {
        try {
            messagingTemplate.convertAndSend(
                    "/topic/projects/" + projectId + "/progress",
                    Map.of(
                            "projectId", projectId,
                            "phaseId", phaseId,
                            "phaseName", phaseName,
                            "progress", progress,
                            "timestamp", System.currentTimeMillis()
                    )
            );
            log.info("进度更新已推送至项目: {}, 阶段: {}, 进度: {}%", projectId, phaseName, progress);
        } catch (Exception e) {
            log.warn("进度更新推送失败: {}", e.getMessage());
        }
    }

    public void pushInspectionAlert(Long projectId, Long phaseId, String phaseName) {
        try {
            messagingTemplate.convertAndSend(
                    "/topic/projects/" + projectId + "/alerts",
                    Map.of(
                            "type", "INSPECTION_REQUIRED",
                            "projectId", projectId,
                            "phaseId", phaseId,
                            "phaseName", phaseName,
                            "message", phaseName + "阶段已完成，等待验收",
                            "timestamp", System.currentTimeMillis()
                    )
            );
            log.info("验收提醒已推送至项目: {}", projectId);
        } catch (Exception e) {
            log.warn("验收提醒推送失败: {}", e.getMessage());
        }
    }

    public void pushPaymentReminder(Long projectId, String milestoneName, BigDecimal amount) {
        try {
            messagingTemplate.convertAndSend(
                    "/topic/projects/" + projectId + "/alerts",
                    Map.of(
                            "type", "PAYMENT_DUE",
                            "projectId", projectId,
                            "milestoneName", milestoneName,
                            "amount", amount,
                            "message", milestoneName + "已到期，金额: " + amount,
                            "timestamp", System.currentTimeMillis()
                    )
            );
            log.info("付款提醒已推送至项目: {}", projectId);
        } catch (Exception e) {
            log.warn("付款提醒推送失败: {}", e.getMessage());
        }
    }
}
