package com.zq.renovation.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zq.renovation.common.dto.GanttDTO;
import com.zq.renovation.common.dto.PhaseDTO;
import com.zq.renovation.common.dto.ProjectCreateDTO;
import com.zq.renovation.common.dto.ProjectDTO;
import com.zq.renovation.common.enums.PhaseName;
import com.zq.renovation.common.enums.PhaseStatus;
import com.zq.renovation.common.enums.ProjectStatus;
import com.zq.renovation.common.exception.BusinessException;
import com.zq.renovation.common.exception.ErrorCode;
import com.zq.renovation.common.util.ProjectNoGenerator;
import com.zq.renovation.dao.mapper.ConstructionPhaseMapper;
import com.zq.renovation.dao.mapper.ProjectMapper;
import com.zq.renovation.dao.mapper.UserMapper;
import com.zq.renovation.entity.ConstructionPhase;
import com.zq.renovation.entity.Project;
import com.zq.renovation.entity.User;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ProjectService {

    private final ProjectMapper projectMapper;
    private final ConstructionPhaseMapper phaseMapper;
    private final UserMapper userMapper;

    @Transactional
    public Project createProject(ProjectCreateDTO dto) {
        Project project = new Project();
        project.setProjectNo(ProjectNoGenerator.generate());
        project.setTitle(dto.getTitle());
        project.setOwnerId(dto.getOwnerId());
        project.setContractorId(dto.getContractorId());
        project.setDesignerId(dto.getDesignerId());
        project.setAddress(dto.getAddress());
        project.setArea(dto.getArea());
        project.setHouseType(dto.getHouseType());
        project.setStyle(dto.getStyle());
        project.setTotalBudget(dto.getTotalBudget());
        project.setStartDate(dto.getStartDate());
        project.setEstimatedEndDate(dto.getEstimatedEndDate());
        project.setStatus(ProjectStatus.DESIGNING);

        projectMapper.insert(project);

        createDefaultPhases(project.getId(), dto.getStartDate(), dto.getEstimatedEndDate());

        return project;
    }

    private void createDefaultPhases(Long projectId, LocalDate startDate, LocalDate estimatedEndDate) {
        List<PhaseName> phaseNames = List.of(
                PhaseName.DEMOLITION,
                PhaseName.PLUMBING,
                PhaseName.MASONRY,
                PhaseName.CARPENTRY,
                PhaseName.PAINTING,
                PhaseName.INSTALLATION,
                PhaseName.SOFT_FURNISHING
        );

        LocalDate currentDate = startDate != null ? startDate : LocalDate.now();
        long totalDays = startDate != null && estimatedEndDate != null
                ? ChronoUnit.DAYS.between(startDate, estimatedEndDate)
                : 70;

        int phaseCount = phaseNames.size();
        long daysPerPhase = totalDays / phaseCount;

        for (int i = 0; i < phaseNames.size(); i++) {
            PhaseName phaseName = phaseNames.get(i);
            ConstructionPhase phase = new ConstructionPhase();
            phase.setProjectId(projectId);
            phase.setName(phaseName.getDescription());
            phase.setSortOrder(i + 1);
            phase.setStatus(PhaseStatus.NOT_STARTED);
            phase.setProgress(0);

            LocalDate phaseStart = currentDate.plusDays((long) i * daysPerPhase);
            LocalDate phaseEnd = i == phaseCount - 1
                    ? (estimatedEndDate != null ? estimatedEndDate : phaseStart.plusDays(daysPerPhase))
                    : currentDate.plusDays((long) (i + 1) * daysPerPhase).minusDays(1);

            phase.setEstimatedStartDate(phaseStart);
            phase.setEstimatedEndDate(phaseEnd);

            phaseMapper.insert(phase);
        }
    }

    public Page<Project> getMyProjects(Long userId, int page, int size) {
        Page<Project> pageParam = new Page<>(page, size);
        return projectMapper.selectPage(pageParam,
                new LambdaQueryWrapper<Project>()
                        .eq(Project::getOwnerId, userId)
                        .or()
                        .eq(Project::getContractorId, userId)
                        .or()
                        .eq(Project::getDesignerId, userId)
                        .orderByDesc(Project::getCreatedAt)
        );
    }

    public ProjectDTO getProjectDetail(Long projectId) {
        Project project = projectMapper.selectById(projectId);
        if (project == null) {
            throw new BusinessException(ErrorCode.PROJECT_NOT_FOUND);
        }

        List<ConstructionPhase> phases = phaseMapper.selectList(
                new LambdaQueryWrapper<ConstructionPhase>()
                        .eq(ConstructionPhase::getProjectId, projectId)
                        .orderByAsc(ConstructionPhase::getSortOrder)
        );

        List<Long> userIds = new ArrayList<>();
        if (project.getOwnerId() != null) userIds.add(project.getOwnerId());
        if (project.getContractorId() != null) userIds.add(project.getContractorId());
        if (project.getDesignerId() != null) userIds.add(project.getDesignerId());

        Map<Long, String> userNames = userIds.isEmpty() ? Map.of() :
                userMapper.selectBatchIds(userIds).stream()
                        .collect(Collectors.toMap(User::getId, User::getRealName));

        List<PhaseDTO> phaseDTOs = phases.stream()
                .map(this::toPhaseDTO)
                .collect(Collectors.toList());

        int overallProgress = calculateOverallProgress(phases);

        return ProjectDTO.builder()
                .id(project.getId())
                .projectNo(project.getProjectNo())
                .title(project.getTitle())
                .ownerId(project.getOwnerId())
                .ownerName(userNames.get(project.getOwnerId()))
                .contractorId(project.getContractorId())
                .contractorName(userNames.get(project.getContractorId()))
                .designerId(project.getDesignerId())
                .designerName(userNames.get(project.getDesignerId()))
                .address(project.getAddress())
                .area(project.getArea())
                .houseType(project.getHouseType())
                .style(project.getStyle())
                .totalBudget(project.getTotalBudget())
                .startDate(project.getStartDate())
                .estimatedEndDate(project.getEstimatedEndDate())
                .actualEndDate(project.getActualEndDate())
                .status(project.getStatus())
                .overallProgress(overallProgress)
                .phases(phaseDTOs)
                .build();
    }

    private PhaseDTO toPhaseDTO(ConstructionPhase phase) {
        boolean isOverdue = isPhaseOverdue(phase);
        long overdueDays = isOverdue ? calculateOverdueDays(phase) : 0;

        return PhaseDTO.builder()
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
                .isOverdue(isOverdue)
                .overdueDays(overdueDays)
                .build();
    }

    private int calculateOverallProgress(List<ConstructionPhase> phases) {
        if (phases == null || phases.isEmpty()) {
            return 0;
        }
        return (int) phases.stream()
                .mapToInt(p -> p.getProgress() != null ? p.getProgress() : 0)
                .average()
                .orElse(0);
    }

    public boolean isPhaseOverdue(ConstructionPhase phase) {
        if (phase.getStatus() == PhaseStatus.COMPLETED || phase.getStatus() == PhaseStatus.ACCEPTED) {
            return false;
        }
        if (phase.getEstimatedEndDate() == null) {
            return false;
        }
        return LocalDate.now().isAfter(phase.getEstimatedEndDate().plusDays(3));
    }

    public long calculateOverdueDays(ConstructionPhase phase) {
        if (phase.getEstimatedEndDate() == null) {
            return 0;
        }
        return ChronoUnit.DAYS.between(phase.getEstimatedEndDate(), LocalDate.now()) - 3;
    }

    @Cacheable(value = "gantt", key = "#projectId")
    public GanttDTO getGanttData(Long projectId) {
        Project project = projectMapper.selectById(projectId);
        if (project == null) {
            throw new BusinessException(ErrorCode.PROJECT_NOT_FOUND);
        }

        List<ConstructionPhase> phases = phaseMapper.selectList(
                new LambdaQueryWrapper<ConstructionPhase>()
                        .eq(ConstructionPhase::getProjectId, projectId)
                        .orderByAsc(ConstructionPhase::getSortOrder)
        );

        List<GanttDTO.PhaseGanttDTO> phaseGanttDTOs = phases.stream()
                .map(phase -> GanttDTO.PhaseGanttDTO.builder()
                        .id(phase.getId())
                        .name(phase.getName())
                        .sortOrder(phase.getSortOrder())
                        .plannedStart(phase.getEstimatedStartDate())
                        .plannedEnd(phase.getEstimatedEndDate())
                        .actualStart(phase.getActualStartDate())
                        .actualEnd(phase.getActualEndDate())
                        .progress(phase.getProgress() != null ? phase.getProgress() : 0)
                        .status(phase.getStatus() != null ? phase.getStatus().getDescription() : "")
                        .isOverdue(isPhaseOverdue(phase))
                        .build())
                .collect(Collectors.toList());

        return GanttDTO.builder()
                .projectId(project.getId())
                .projectName(project.getTitle())
                .phases(phaseGanttDTOs)
                .build();
    }
}
