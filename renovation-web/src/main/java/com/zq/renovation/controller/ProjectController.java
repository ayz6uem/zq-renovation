package com.zq.renovation.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zq.renovation.common.dto.GanttDTO;
import com.zq.renovation.common.dto.ProjectCreateDTO;
import com.zq.renovation.common.dto.ProjectDTO;
import com.zq.renovation.common.result.Result;
import com.zq.renovation.entity.Project;
import com.zq.renovation.service.PhaseService;
import com.zq.renovation.service.ProjectService;
import com.zq.renovation.service.security.SecurityUtil;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/projects")
@RequiredArgsConstructor
public class ProjectController {

    private final ProjectService projectService;
    private final PhaseService phaseService;

    @PostMapping
    @PreAuthorize("hasRole('ADMIN') or hasRole('CONTRACTOR')")
    public Result<Project> createProject(@Valid @RequestBody ProjectCreateDTO dto) {
        Project project = projectService.createProject(dto);
        return Result.success("项目创建成功", project);
    }

    @GetMapping("/mine")
    public Result<Page<Project>> getMyProjects(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        Long userId = SecurityUtil.getCurrentUserId();
        Page<Project> projects = projectService.getMyProjects(userId, page, size);
        return Result.success(projects);
    }

    @GetMapping("/{id}")
    public Result<ProjectDTO> getProjectDetail(@PathVariable Long id) {
        ProjectDTO project = projectService.getProjectDetail(id);
        return Result.success(project);
    }

    @GetMapping("/{id}/gantt")
    public Result<GanttDTO> getGanttData(@PathVariable Long id) {
        GanttDTO ganttDTO = projectService.getGanttData(id);
        return Result.success(ganttDTO);
    }
}
