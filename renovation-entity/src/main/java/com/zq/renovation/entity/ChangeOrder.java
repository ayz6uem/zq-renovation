package com.zq.renovation.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.zq.renovation.common.enums.ChangeStatus;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_change_order")
public class ChangeOrder extends BaseEntity {

    private Long projectId;

    private String description;

    private String originalScope;

    private String newScope;

    private BigDecimal costImpact;

    private Integer scheduleImpact;

    private ChangeStatus status;

    private Long requestedBy;

    private LocalDateTime requestedAt;

    private LocalDateTime approvedAt;
}
