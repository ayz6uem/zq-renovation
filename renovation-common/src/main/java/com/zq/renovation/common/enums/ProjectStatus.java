package com.zq.renovation.common.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum ProjectStatus {

    DESIGNING("设计中"),
    CONTRACTED("已签约"),
    IN_PROGRESS("施工中"),
    SUSPENDED("已暂停"),
    COMPLETED("已完成"),
    CLOSED("已关闭");

    private final String description;
}
