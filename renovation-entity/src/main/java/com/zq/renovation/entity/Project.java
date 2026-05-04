package com.zq.renovation.entity;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import com.baomidou.mybatisplus.annotation.TableName;
import com.zq.renovation.common.enums.HouseType;
import com.zq.renovation.common.enums.ProjectStatus;
import com.zq.renovation.common.enums.Style;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_project")
public class Project extends BaseEntity {

    @ExcelProperty("项目编号")
    private String projectNo;

    @ExcelProperty("项目名称")
    private String title;

    @ExcelIgnore
    private Long ownerId;

    @ExcelIgnore
    private Long contractorId;

    @ExcelIgnore
    private Long designerId;

    @ExcelIgnore
    private String address;

    @ExcelProperty("面积(㎡)")
    private BigDecimal area;

    @ExcelIgnore
    private HouseType houseType;

    @ExcelIgnore
    private Style style;

    @ExcelProperty("总预算")
    private BigDecimal totalBudget;

    @ExcelProperty("开始日期")
    private LocalDate startDate;

    @ExcelProperty("预计结束日期")
    private LocalDate estimatedEndDate;

    @ExcelProperty("实际结束日期")
    private LocalDate actualEndDate;

    @ExcelProperty("状态")
    private ProjectStatus status;
}
