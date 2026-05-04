package com.zq.renovation.entity;

import com.alibaba.excel.annotation.ExcelProperty;
import com.baomidou.mybatisplus.annotation.TableName;
import com.zq.renovation.common.enums.PhaseStatus;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_construction_phase")
public class ConstructionPhase extends BaseEntity {

    private Long projectId;

    @ExcelProperty("阶段名称")
    private String name;

    @ExcelProperty("排序")
    private Integer sortOrder;

    @ExcelProperty("预计开始日期")
    private LocalDate estimatedStartDate;

    @ExcelProperty("预计结束日期")
    private LocalDate estimatedEndDate;

    @ExcelProperty("实际开始日期")
    private LocalDate actualStartDate;

    @ExcelProperty("实际结束日期")
    private LocalDate actualEndDate;

    @ExcelProperty("状态")
    private PhaseStatus status;

    @ExcelProperty("进度")
    private Integer progress;

    private Long supervisorId;
}
