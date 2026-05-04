package com.zq.renovation.common.dto;

import com.zq.renovation.common.enums.PhaseStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PhaseDTO {

    private Long id;
    private Long projectId;
    private String name;
    private Integer sortOrder;
    private LocalDate estimatedStartDate;
    private LocalDate estimatedEndDate;
    private LocalDate actualStartDate;
    private LocalDate actualEndDate;
    private PhaseStatus status;
    private Integer progress;
    private Long supervisorId;
    private String supervisorName;
    private Boolean isOverdue;
    private Long overdueDays;
    private List<TaskDTO> tasks;
}
