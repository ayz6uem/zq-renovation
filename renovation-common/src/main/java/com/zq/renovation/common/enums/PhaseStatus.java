package com.zq.renovation.common.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum PhaseStatus {

    NOT_STARTED("未开始"),
    IN_PROGRESS("进行中"),
    COMPLETED("已完成"),
    ACCEPTED("已验收"),
    REJECTED("已驳回");

    private final String description;
}
