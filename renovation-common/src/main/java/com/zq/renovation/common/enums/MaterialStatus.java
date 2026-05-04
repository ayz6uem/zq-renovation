package com.zq.renovation.common.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum MaterialStatus {

    PENDING("待采购"),
    ORDERED("已下单"),
    DELIVERED("已到场"),
    INSTALLED("已安装");

    private final String description;
}
