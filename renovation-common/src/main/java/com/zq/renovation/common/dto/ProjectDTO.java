package com.zq.renovation.common.dto;

import com.zq.renovation.common.enums.HouseType;
import com.zq.renovation.common.enums.ProjectStatus;
import com.zq.renovation.common.enums.Style;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProjectDTO {

    private Long id;
    private String projectNo;
    private String title;
    private Long ownerId;
    private String ownerName;
    private Long contractorId;
    private String contractorName;
    private Long designerId;
    private String designerName;
    private String address;
    private BigDecimal area;
    private HouseType houseType;
    private Style style;
    private BigDecimal totalBudget;
    private BigDecimal spentAmount;
    private LocalDate startDate;
    private LocalDate estimatedEndDate;
    private LocalDate actualEndDate;
    private ProjectStatus status;
    private Integer overallProgress;
    private List<PhaseDTO> phases;
}
