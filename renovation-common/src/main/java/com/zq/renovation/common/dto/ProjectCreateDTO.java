package com.zq.renovation.common.dto;

import com.zq.renovation.common.enums.HouseType;
import com.zq.renovation.common.enums.Style;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class ProjectCreateDTO {

    @NotBlank(message = "项目名称不能为空")
    private String title;

    @NotNull(message = "业主ID不能为空")
    private Long ownerId;

    private Long contractorId;

    private Long designerId;

    private String address;

    private BigDecimal area;

    private HouseType houseType;

    private Style style;

    private BigDecimal totalBudget;

    private LocalDate startDate;

    private LocalDate estimatedEndDate;
}
