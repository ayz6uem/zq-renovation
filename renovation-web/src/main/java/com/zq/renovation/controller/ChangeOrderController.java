package com.zq.renovation.controller;

import com.zq.renovation.common.result.Result;
import com.zq.renovation.entity.ChangeOrder;
import com.zq.renovation.service.ChangeOrderService;
import com.zq.renovation.service.security.SecurityUtil;
import jakarta.validation.Valid;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/change-orders")
@RequiredArgsConstructor
public class ChangeOrderController {

    private final ChangeOrderService changeOrderService;

    @PostMapping
    @PreAuthorize("hasRole('CONTRACTOR') or hasRole('DESIGNER') or hasRole('ADMIN')")
    public Result<ChangeOrder> createChangeOrder(@Valid @RequestBody CreateChangeOrderRequest request) {
        Long userId = SecurityUtil.getCurrentUserId();
        ChangeOrder order = changeOrderService.createChangeOrder(
                request.getProjectId(),
                request.getDescription(),
                request.getOriginalScope(),
                request.getNewScope(),
                request.getCostImpact(),
                request.getScheduleImpact(),
                userId
        );
        return Result.success("变更单创建成功", order);
    }

    @PutMapping("/{id}/approve")
    @PreAuthorize("hasRole('OWNER') or hasRole('ADMIN')")
    public Result<Void> approveChangeOrder(
            @PathVariable Long id,
            @RequestParam boolean approved
    ) {
        changeOrderService.approveChangeOrder(id, approved);
        return Result.success(approved ? "变更单已通过" : "变更单已驳回");
    }

    @GetMapping("/project/{projectId}")
    public Result<List<ChangeOrder>> getChangeOrdersByProject(@PathVariable Long projectId) {
        List<ChangeOrder> orders = changeOrderService.getChangeOrdersByProject(projectId);
        return Result.success(orders);
    }

    @Data
    public static class CreateChangeOrderRequest {
        private Long projectId;
        private String description;
        private String originalScope;
        private String newScope;
        private BigDecimal costImpact;
        private Integer scheduleImpact;
    }
}
