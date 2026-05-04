package com.zq.renovation.controller;

import com.zq.renovation.common.enums.InspectionResult;
import com.zq.renovation.common.enums.InspectionType;
import com.zq.renovation.common.result.Result;
import com.zq.renovation.entity.QualityInspection;
import com.zq.renovation.service.InspectionService;
import com.zq.renovation.service.security.SecurityUtil;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class InspectionController {

    private final InspectionService inspectionService;

    @PostMapping("/phases/{phaseId}/inspection-apply")
    @PreAuthorize("hasRole('CONTRACTOR') or hasRole('ADMIN')")
    public Result<Void> applyForInspection(@PathVariable Long phaseId) {
        Long userId = SecurityUtil.getCurrentUserId();
        inspectionService.applyForInspection(phaseId, userId);
        return Result.success();
    }

    @PostMapping("/phases/{phaseId}/inspection")
    @PreAuthorize("hasRole('OWNER') or hasRole('SUPERVISOR') or hasRole('ADMIN')")
    public Result<QualityInspection> submitInspection(
            @PathVariable Long phaseId,
            @RequestBody InspectionRequest request
    ) {
        Long userId = SecurityUtil.getCurrentUserId();
        QualityInspection inspection = inspectionService.submitInspection(
                phaseId,
                userId,
                request.getInspectionType(),
                request.getItems(),
                request.getOverallResult(),
                request.getIssues(),
                request.getImages()
        );
        return Result.success(inspection);
    }

    @GetMapping("/phases/{phaseId}/inspections")
    public Result<List<QualityInspection>> getInspections(@PathVariable Long phaseId) {
        List<QualityInspection> inspections = inspectionService.getInspectionsByPhase(phaseId);
        return Result.success(inspections);
    }

    @Data
    public static class InspectionRequest {
        private InspectionType inspectionType;
        private List<Map<String, Object>> items;
        private InspectionResult overallResult;
        private List<Map<String, Object>> issues;
        private List<String> images;
    }
}
