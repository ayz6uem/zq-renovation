package com.zq.renovation.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.zq.renovation.common.enums.InspectionResult;
import com.zq.renovation.common.enums.InspectionType;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_quality_inspection")
public class QualityInspection extends BaseEntity {

    private Long projectId;

    private Long phaseId;

    private Long inspectorId;

    private InspectionType inspectionType;

    private String items;

    private InspectionResult overallResult;

    private String issues;

    private String images;

    private LocalDateTime inspectedAt;
}
