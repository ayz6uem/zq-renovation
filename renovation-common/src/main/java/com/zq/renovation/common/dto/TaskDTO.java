package com.zq.renovation.common.dto;

import com.zq.renovation.common.enums.TaskStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TaskDTO {

    private Long id;
    private Long phaseId;
    private String name;
    private String description;
    private Integer estimatedDays;
    private Integer actualDays;
    private TaskStatus status;
    private List<String> images;
    private String remark;
}
