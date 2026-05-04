package com.zq.renovation.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.zq.renovation.common.enums.TaskStatus;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_phase_task")
public class PhaseTask extends BaseEntity {

    private Long phaseId;

    private String name;

    private String description;

    private Integer estimatedDays;

    private Integer actualDays;

    private TaskStatus status;

    private String images;

    private String remark;
}
