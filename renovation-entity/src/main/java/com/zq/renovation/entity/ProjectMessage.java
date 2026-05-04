package com.zq.renovation.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.zq.renovation.common.enums.MessageType;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_project_message")
public class ProjectMessage extends BaseEntity {

    private Long projectId;

    private Long senderId;

    private String content;

    private String images;

    private MessageType type;
}
