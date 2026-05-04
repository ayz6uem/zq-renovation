package com.zq.renovation.common.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum InspectionType {

    OWNER("业主验收"),
    CONTRACTOR("施工方自检"),
    THIRD_PARTY("第三方监理");

    private final String description;
}
