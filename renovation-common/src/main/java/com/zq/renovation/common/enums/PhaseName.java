package com.zq.renovation.common.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum PhaseName {

    DEMOLITION("拆除"),
    PLUMBING("水电"),
    MASONRY("泥工"),
    CARPENTRY("木工"),
    PAINTING("油漆"),
    INSTALLATION("安装"),
    SOFT_FURNISHING("软装");

    private final String description;
}
