package com.zq.renovation.common.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum PaymentStatus {

    PENDING("待付款"),
    DUE("已到期"),
    PAID("已付款"),
    OVERDUE("已逾期");

    private final String description;
}
