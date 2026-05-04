package com.zq.renovation.common.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum DesignStatus {

    DRAFT("草稿"),
    SUBMITTED("已提交"),
    APPROVED("已通过"),
    REJECTED("已驳回");

    private final String description;
}
