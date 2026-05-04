package com.zq.renovation.entity;

import com.alibaba.excel.annotation.ExcelProperty;
import com.baomidou.mybatisplus.annotation.TableName;
import com.zq.renovation.common.enums.PaymentStatus;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_payment_milestone")
public class PaymentMilestone extends BaseEntity {

    private Long projectId;

    @ExcelProperty("名称")
    private String name;

    @ExcelProperty("比例(%)")
    private BigDecimal percentage;

    @ExcelProperty("金额")
    private BigDecimal amount;

    @ExcelProperty("付款条件")
    private String dueCondition;

    @ExcelProperty("状态")
    private PaymentStatus status;

    private LocalDateTime paidAt;
}
