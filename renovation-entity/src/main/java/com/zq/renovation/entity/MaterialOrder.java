package com.zq.renovation.entity;

import com.alibaba.excel.annotation.ExcelProperty;
import com.baomidou.mybatisplus.annotation.TableName;
import com.zq.renovation.common.enums.MaterialStatus;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_material_order")
public class MaterialOrder extends BaseEntity {

    private Long projectId;

    private Long phaseId;

    @ExcelProperty("材料名称")
    private String materialName;

    @ExcelProperty("品牌")
    private String brand;

    @ExcelProperty("规格型号")
    private String specification;

    @ExcelProperty("数量")
    private Integer quantity;

    @ExcelProperty("单位")
    private String unit;

    @ExcelProperty("单价")
    private BigDecimal unitPrice;

    @ExcelProperty("总价")
    private BigDecimal totalPrice;

    @ExcelProperty("供应商")
    private String supplier;

    @ExcelProperty("状态")
    private MaterialStatus status;

    private LocalDateTime orderedAt;

    private LocalDateTime deliveredAt;
}
