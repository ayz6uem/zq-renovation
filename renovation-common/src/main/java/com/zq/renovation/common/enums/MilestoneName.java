package com.zq.renovation.common.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum MilestoneName {

    FIRST_PAYMENT("首付款"),
    PLUMBING_PAYMENT("水电验收款"),
    MIDTERM_PAYMENT("中期款"),
    FINAL_PAYMENT("尾款");

    private final String description;
}
