package com.zq.renovation.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.zq.renovation.common.dto.TaskDTO;
import com.zq.renovation.common.enums.InspectionResult;
import com.zq.renovation.common.enums.InspectionType;
import com.zq.renovation.common.enums.PhaseStatus;
import com.zq.renovation.common.enums.TaskStatus;
import com.zq.renovation.common.exception.BusinessException;
import com.zq.renovation.common.exception.ErrorCode;
import com.zq.renovation.common.util.JsonUtil;
import com.zq.renovation.dao.mapper.ConstructionPhaseMapper;
import com.zq.renovation.dao.mapper.PhaseTaskMapper;
import com.zq.renovation.dao.mapper.QualityInspectionMapper;
import com.zq.renovation.entity.ConstructionPhase;
import com.zq.renovation.entity.PhaseTask;
import com.zq.renovation.entity.QualityInspection;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class InspectionService {

    private final QualityInspectionMapper inspectionMapper;
    private final ConstructionPhaseMapper phaseMapper;
    private final PhaseTaskMapper taskMapper;

    @Transactional
    public void applyForInspection(Long phaseId, Long inspectorId) {
        ConstructionPhase phase = phaseMapper.selectById(phaseId);
        if (phase == null) {
            throw new BusinessException("阶段不存在");
        }

        if (phase.getStatus() != PhaseStatus.COMPLETED) {
            throw new BusinessException("阶段未完成，无法申请验收");
        }
    }

    @Transactional
    public QualityInspection submitInspection(
            Long phaseId,
            Long inspectorId,
            InspectionType inspectionType,
            List<Map<String, Object>> items,
            InspectionResult overallResult,
            List<Map<String, Object>> issues,
            List<String> images
    ) {
        ConstructionPhase phase = phaseMapper.selectById(phaseId);
        if (phase == null) {
            throw new BusinessException("阶段不存在");
        }

        if (images == null || images.isEmpty()) {
            throw new BusinessException(ErrorCode.INSPECTION_NO_PHOTOS);
        }

        QualityInspection inspection = new QualityInspection();
        inspection.setProjectId(phase.getProjectId());
        inspection.setPhaseId(phaseId);
        inspection.setInspectorId(inspectorId);
        inspection.setInspectionType(inspectionType);
        inspection.setItems(JsonUtil.toJson(items));
        inspection.setOverallResult(overallResult);
        inspection.setIssues(JsonUtil.toJson(issues));
        inspection.setImages(JsonUtil.toJson(images));
        inspection.setInspectedAt(LocalDateTime.now());

        inspectionMapper.insert(inspection);

        handleInspectionResult(phase, overallResult);

        return inspection;
    }

    private void handleInspectionResult(ConstructionPhase phase, InspectionResult result) {
        switch (result) {
            case PASSED:
                phase.setStatus(PhaseStatus.ACCEPTED);
                phaseMapper.updateById(phase);
                break;

            case CONDITIONALLY_PASSED:
                phase.setStatus(PhaseStatus.ACCEPTED);
                phaseMapper.updateById(phase);
                break;

            case FAILED:
                phase.setStatus(PhaseStatus.REJECTED);
                phaseMapper.updateById(phase);

                List<PhaseTask> tasks = taskMapper.selectList(
                        new LambdaQueryWrapper<PhaseTask>()
                                .eq(PhaseTask::getPhaseId, phase.getId())
                );

                for (PhaseTask task : tasks) {
                    if (task.getStatus() == TaskStatus.COMPLETED) {
                        task.setStatus(TaskStatus.REWORK);
                        taskMapper.updateById(task);
                    }
                }
                break;
        }
    }

    public List<QualityInspection> getInspectionsByPhase(Long phaseId) {
        return inspectionMapper.selectList(
                new LambdaQueryWrapper<QualityInspection>()
                        .eq(QualityInspection::getPhaseId, phaseId)
                        .orderByDesc(QualityInspection::getCreatedAt)
        );
    }

    public QualityInspection getLatestInspection(Long phaseId) {
        List<QualityInspection> inspections = getInspectionsByPhase(phaseId);
        return inspections.isEmpty() ? null : inspections.get(0);
    }
}
