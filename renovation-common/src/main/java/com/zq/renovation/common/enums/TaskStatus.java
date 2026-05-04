package com.zq.renovation.common.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum TaskStatus {

    PENDING("待开始"),
    IN_PROGRESS("进行中"),
    COMPLETED("已完成"),
    REWORK("返工");

    private final String description;
}
