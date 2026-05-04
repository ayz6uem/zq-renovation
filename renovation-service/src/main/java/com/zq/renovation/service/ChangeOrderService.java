package com.zq.renovation.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.zq.renovation.common.enums.ChangeStatus;
import com.zq.renovation.common.enums.PhaseStatus;
import com.zq.renovation.common.exception.BusinessException;
import com.zq.renovation.dao.mapper.ChangeOrderMapper;
import com.zq.renovation.dao.mapper.ConstructionPhaseMapper;
import com.zq.renovation.dao.mapper.ProjectMapper;
import com.zq.renovation.entity.ChangeOrder;
import com.zq.renovation.entity.ConstructionPhase;
import com.zq.renovation.entity.Project;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ChangeOrderService {

    private final ChangeOrderMapper changeOrderMapper;
    private final ProjectMapper projectMapper;
    private final ConstructionPhaseMapper phaseMapper;

    @Transactional
    public ChangeOrder createChangeOrder(
            Long projectId,
            String description,
            String originalScope,
            String newScope,
            BigDecimal costImpact,
            Integer scheduleImpact,
            Long requestedBy
    ) {
        List<ChangeOrder> pendingOrders = changeOrderMapper.selectList(
                new LambdaQueryWrapper<ChangeOrder>()
                        .eq(ChangeOrder::getProjectId, projectId)
                        .eq(ChangeOrder::getStatus, ChangeStatus.PENDING)
        );

        if (!pendingOrders.isEmpty()) {
            throw new BusinessException("存在待审批的变更单，请先处理");
        }

        ChangeOrder order = new ChangeOrder();
        order.setProjectId(projectId);
        order.setDescription(description);
        order.setOriginalScope(originalScope);
        order.setNewScope(newScope);
        order.setCostImpact(costImpact);
        order.setScheduleImpact(scheduleImpact);
        order.setStatus(ChangeStatus.PENDING);
        order.setRequestedBy(requestedBy);
        order.setRequestedAt(LocalDateTime.now());

        changeOrderMapper.insert(order);

        return order;
    }

    @Transactional
    public void approveChangeOrder(Long orderId, boolean approved) {
        ChangeOrder order = changeOrderMapper.selectById(orderId);
        if (order == null) {
            throw new BusinessException("变更单不存在");
        }

        if (order.getStatus() != ChangeStatus.PENDING) {
            throw new BusinessException("变更单状态不允许审批");
        }

        if (approved) {
            order.setStatus(ChangeStatus.APPROVED);
            order.setApprovedAt(LocalDateTime.now());
            changeOrderMapper.updateById(order);

            applyChanges(order);
        } else {
            order.setStatus(ChangeStatus.REJECTED);
            order.setApprovedAt(LocalDateTime.now());
            changeOrderMapper.updateById(order);
        }
    }

    private void applyChanges(ChangeOrder order) {
        Project project = projectMapper.selectById(order.getProjectId());
        if (project != null && order.getCostImpact() != null) {
            project.setTotalBudget(project.getTotalBudget().add(order.getCostImpact()));
            projectMapper.updateById(project);
        }

        if (order.getScheduleImpact() != null && order.getScheduleImpact() != 0) {
            List<ConstructionPhase> phases = phaseMapper.selectList(
                    new LambdaQueryWrapper<ConstructionPhase>()
                            .eq(ConstructionPhase::getProjectId, order.getProjectId())
                            .orderByAsc(ConstructionPhase::getSortOrder)
            );

            for (ConstructionPhase phase : phases) {
                if (phase.getStatus() == PhaseStatus.NOT_STARTED || phase.getStatus() == PhaseStatus.IN_PROGRESS) {
                    if (phase.getEstimatedStartDate() != null) {
                        phase.setEstimatedStartDate(
                                phase.getEstimatedStartDate().plusDays(order.getScheduleImpact())
                        );
                    }
                    if (phase.getEstimatedEndDate() != null) {
                        phase.setEstimatedEndDate(
                                phase.getEstimatedEndDate().plusDays(order.getScheduleImpact())
                        );
                    }
                    phaseMapper.updateById(phase);
                }
            }
        }
    }

    public List<ChangeOrder> getChangeOrdersByProject(Long projectId) {
        return changeOrderMapper.selectList(
                new LambdaQueryWrapper<ChangeOrder>()
                        .eq(ChangeOrder::getProjectId, projectId)
                        .orderByDesc(ChangeOrder::getCreatedAt)
        );
    }

    public ChangeOrder getById(Long orderId) {
        return changeOrderMapper.selectById(orderId);
    }
}
