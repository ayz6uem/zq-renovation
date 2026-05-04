package com.zq.renovation.common.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum ChangeStatus {

    PENDING("待审批"),
    APPROVED("已通过"),
    REJECTED("已驳回");

    private final String description;
}
