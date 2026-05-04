package com.zq.renovation.common.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum MessageType {

    GENERAL("普通消息"),
    ISSUE("问题反馈"),
    REMINDER("提醒消息");

    private final String description;
}
