package com.zq.renovation.common.exception;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum ErrorCode {

    SUCCESS(200, "操作成功"),
    BAD_REQUEST(400, "请求参数错误"),
    UNAUTHORIZED(401, "未授权"),
    FORBIDDEN(403, "禁止访问"),
    NOT_FOUND(404, "资源不存在"),
    
    // 业务错误码 10000-19999
    PHASE_ORDER_ERROR(10001, "施工阶段必须按顺序推进"),
    PHASE_NOT_COMPLETED(10002, "上一阶段未完成"),
    INSPECTION_FAILED(10003, "验收不通过，需要返工"),
    INSPECTION_NO_PHOTOS(10004, "验收需要拍照留证"),
    CHANGE_ORDER_PENDING(10005, "变更单已在审批中"),
    MILESTONE_NOT_DUE(10006, "付款条件未满足"),
    PHASE_OVERDUE(10007, "阶段已超期"),
    PROJECT_NOT_FOUND(10008, "项目不存在"),
    USER_NOT_FOUND(10009, "用户不存在"),
    PASSWORD_ERROR(10010, "密码错误"),
    USER_DISABLED(10011, "用户已禁用"),
    TOKEN_INVALID(10012, "Token 无效"),
    TOKEN_EXPIRED(10013, "Token 已过期");

    private final Integer code;
    private final String message;
}
