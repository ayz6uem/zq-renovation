package com.zq.renovation.common.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum Style {

    MODERN("现代简约"),
    CHINESE("中式"),
    EUROPEAN("欧式"),
    JAPANESE("日式"),
    INDUSTRIAL("工业风"),
    MINIMALIST("极简"),
    MIXED("混搭");

    private final String description;
}
