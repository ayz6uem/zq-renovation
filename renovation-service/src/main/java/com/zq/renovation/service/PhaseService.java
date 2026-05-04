package com.zq.renovation.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.zq.renovation.common.enums.PhaseStatus;
import com.zq.renovation.common.exception.BusinessException;
import com.zq.renovation.common.exception.ErrorCode;
import com.zq.renovation.dao.mapper.ConstructionPhaseMapper;
import com.zq.renovation.dao.mapper.PhaseTaskMapper;
import com.zq.renovation.dao.mapper.ProjectMapper;
import com.zq.renovation.entity.ConstructionPhase;
import com.zq.renovation.entity.PhaseTask;
import com.zq.renovation.entity.Project;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PhaseService {

    private final ConstructionPhaseMapper phaseMapper;
    private final PhaseTaskMapper taskMapper;
    private final ProjectMapper projectMapper;

    @Transactional
    public void updatePhaseProgress(Long phaseId, Integer progress) {
        ConstructionPhase phase = phaseMapper.selectById(phaseId);
        if (phase == null) {
            throw new BusinessException("阶段不存在");
        }

        validatePhaseOrder(phase);

        if (phase.getStatus() == PhaseStatus.NOT_STARTED) {
            phase.setStatus(PhaseStatus.IN_PROGRESS);
            phase.setActualStartDate(LocalDate.now());
        }

        phase.setProgress(progress);
        phaseMapper.updateById(phase);

        if (progress >= 100) {
            phase.setStatus(PhaseStatus.COMPLETED);
            phase.setActualEndDate(LocalDate.now());
            phaseMapper.updateById(phase);
        }
    }

    private void validatePhaseOrder(ConstructionPhase currentPhase) {
        if (currentPhase.getSortOrder() == null || currentPhase.getSortOrder() <= 1) {
            return;
        }

        List<ConstructionPhase> allPhases = phaseMapper.selectList(
                new LambdaQueryWrapper<ConstructionPhase>()
                        .eq(ConstructionPhase::getProjectId, currentPhase.getProjectId())
                        .orderByAsc(ConstructionPhase::getSortOrder)
        );

        for (ConstructionPhase phase : allPhases) {
            if (phase.getSortOrder() < currentPhase.getSortOrder()) {
                if (phase.getStatus() != PhaseStatus.COMPLETED
                        && phase.getStatus() != PhaseStatus.ACCEPTED) {
                    throw new BusinessException(ErrorCode.PHASE_ORDER_ERROR);
                }
            }
        }
    }

    public List<ConstructionPhase> getPhasesByProject(Long projectId) {
        return phaseMapper.selectList(
                new LambdaQueryWrapper<ConstructionPhase>()
                        .eq(ConstructionPhase::getProjectId, projectId)
                        .orderByAsc(ConstructionPhase::getSortOrder)
        );
    }

    public List<PhaseTask> getTasksByPhase(Long phaseId) {
        return taskMapper.selectList(
                new LambdaQueryWrapper<PhaseTask>()
                        .eq(PhaseTask::getPhaseId, phaseId)
                        .orderByAsc(PhaseTask::getCreatedAt)
        );
    }

    @Transactional
    public void updateTaskStatus(Long taskId, com.zq.renovation.common.enums.TaskStatus status, String remark) {
        PhaseTask task = taskMapper.selectById(taskId);
        if (task == null) {
            throw new BusinessException("任务不存在");
        }

        task.setStatus(status);
        if (remark != null) {
            task.setRemark(remark);
        }
        taskMapper.updateById(task);
    }

    @Transactional
    public void uploadTaskPhotos(Long taskId, List<String> imageUrls) {
        PhaseTask task = taskMapper.selectById(taskId);
        if (task == null) {
            throw new BusinessException("任务不存在");
        }

        String existingImages = task.getImages();
        List<String> allImages = new java.util.ArrayList<>();
        if (existingImages != null && !existingImages.isEmpty()) {
            allImages.addAll(com.zq.renovation.common.util.JsonUtil.fromJsonList(existingImages, String.class));
        }
        allImages.addAll(imageUrls);

        task.setImages(com.zq.renovation.common.util.JsonUtil.toJson(allImages));
        taskMapper.updateById(task);
    }

    public ConstructionPhase getById(Long phaseId) {
        return phaseMapper.selectById(phaseId);
    }
}
