package com.zq.renovation.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.zq.renovation.common.enums.DesignStatus;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_design_scheme")
public class DesignScheme extends BaseEntity {

    private Long projectId;

    private Integer version;

    private String title;

    private String description;

    private String floorPlan;

    private String effectImages;

    private String materialList;

    private DesignStatus status;
}
