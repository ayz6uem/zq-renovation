package com.zq.renovation.controller;

import com.zq.renovation.common.dto.PhaseDTO;
import com.zq.renovation.common.dto.TaskDTO;
import com.zq.renovation.common.enums.TaskStatus;
import com.zq.renovation.common.result.Result;
import com.zq.renovation.common.util.JsonUtil;
import com.zq.renovation.entity.ConstructionPhase;
import com.zq.renovation.entity.PhaseTask;
import com.zq.renovation.service.PhaseService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/phases")
@RequiredArgsConstructor
public class PhaseController {

    private final PhaseService phaseService;

    @PutMapping("/{id}/progress")
    @PreAuthorize("hasRole('CONTRACTOR') or hasRole('ADMIN')")
    public Result<Void> updatePhaseProgress(
            @PathVariable Long id,
            @RequestParam Integer progress
    ) {
        phaseService.updatePhaseProgress(id, progress);
        return Result.success();
    }

    @PostMapping("/{phaseId}/tasks/{taskId}/photos")
    @PreAuthorize("hasRole('CONTRACTOR') or hasRole('ADMIN')")
    public Result<Void> uploadTaskPhotos(
            @PathVariable Long phaseId,
            @PathVariable Long taskId,
            @RequestBody List<String> imageUrls
    ) {
        phaseService.uploadTaskPhotos(taskId, imageUrls);
        return Result.success();
    }

    @GetMapping("/{id}")
    public Result<PhaseDTO> getPhaseDetail(@PathVariable Long id) {
        ConstructionPhase phase = phaseService.getById(id);
        if (phase == null) {
            return Result.error("阶段不存在");
        }

        List<PhaseTask> tasks = phaseService.getTasksByPhase(id);
        List<TaskDTO> taskDTOs = tasks.stream()
                .map(this::toTaskDTO)
                .collect(Collectors.toList());

        PhaseDTO dto = PhaseDTO.builder()
                .id(phase.getId())
                .projectId(phase.getProjectId())
                .name(phase.getName())
                .sortOrder(phase.getSortOrder())
                .estimatedStartDate(phase.getEstimatedStartDate())
                .estimatedEndDate(phase.getEstimatedEndDate())
                .actualStartDate(phase.getActualStartDate())
                .actualEndDate(phase.getActualEndDate())
                .status(phase.getStatus())
                .progress(phase.getProgress())
                .supervisorId(phase.getSupervisorId())
                .tasks(taskDTOs)
                .build();

        return Result.success(dto);
    }

    private TaskDTO toTaskDTO(PhaseTask task) {
        return TaskDTO.builder()
                .id(task.getId())
                .phaseId(task.getPhaseId())
                .name(task.getName())
                .description(task.getDescription())
                .estimatedDays(task.getEstimatedDays())
                .actualDays(task.getActualDays())
                .status(task.getStatus())
                .images(JsonUtil.fromJsonList(task.getImages(), String.class))
                .remark(task.getRemark())
                .build();
    }
}
