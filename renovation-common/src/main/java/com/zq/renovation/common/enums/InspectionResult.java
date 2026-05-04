package com.zq.renovation.common.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum InspectionResult {

    PASSED("通过"),
    CONDITIONALLY_PASSED("有条件通过"),
    FAILED("未通过");

    private final String description;
}
