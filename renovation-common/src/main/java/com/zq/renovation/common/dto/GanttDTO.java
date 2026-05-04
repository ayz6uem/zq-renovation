package com.zq.renovation.common.dto;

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
public class GanttDTO {

    private Long projectId;
    private String projectName;
    private List<PhaseGanttDTO> phases;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PhaseGanttDTO {
        private Long id;
        private String name;
        private Integer sortOrder;
        private LocalDate plannedStart;
        private LocalDate plannedEnd;
        private LocalDate actualStart;
        private LocalDate actualEnd;
        private Integer progress;
        private String status;
        private Boolean isOverdue;
    }
}
