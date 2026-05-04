package com.zq.renovation.common.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum UserRole {

    OWNER("业主"),
    CONTRACTOR("施工方"),
    DESIGNER("设计师"),
    SUPERVISOR("监理"),
    ADMIN("管理员");

    private final String description;
}
