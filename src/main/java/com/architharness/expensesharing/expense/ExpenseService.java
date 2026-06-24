package com.architharness.expensesharing.expense;

import com.architharness.expensesharing.common.BadRequestException;
import com.architharness.expensesharing.group.ExpenseGroup;
import com.architharness.expensesharing.group.GroupService;
import com.architharness.expensesharing.user.AppUser;
import com.architharness.expensesharing.user.UserService;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ExpenseService {

    private final ExpenseRepository expenseRepository;
    private final GroupService groupService;
    private final UserService userService;

    public ExpenseService(ExpenseRepository expenseRepository, GroupService groupService, UserService userService) {
        this.expenseRepository = expenseRepository;
        this.groupService = groupService;
        this.userService = userService;
    }

    @Transactional
    public ExpenseResponse create(Long groupId, ExpenseRequest request) {
        ExpenseGroup group = groupService.getEntity(groupId);
        AppUser paidBy = userService.getEntity(request.paidByUserId());
        ensureGroupMember(group, paidBy);

        Set<AppUser> participants = new LinkedHashSet<>();
        for (Long participantId : request.participantUserIds()) {
            AppUser participant = userService.getEntity(participantId);
            ensureGroupMember(group, participant);
            participants.add(participant);
        }

        Expense expense = new Expense(
                group,
                request.description().trim(),
                normalizeAmount(request.amount()),
                paidBy,
                participants
        );

        return ExpenseResponse.from(expenseRepository.save(expense));
    }

    @Transactional(readOnly = true)
    public List<ExpenseResponse> listForGroup(Long groupId) {
        groupService.getEntity(groupId);
        return expenseRepository.findByGroupId(groupId).stream()
                .map(ExpenseResponse::from)
                .toList();
    }

    private static BigDecimal normalizeAmount(BigDecimal amount) {
        return amount.setScale(2, RoundingMode.HALF_UP);
    }

    private static void ensureGroupMember(ExpenseGroup group, AppUser user) {
        boolean isMember = group.getMembers().stream()
                .anyMatch(member -> member.getId().equals(user.getId()));
        if (!isMember) {
            throw new BadRequestException("User %d is not a member of group %d".formatted(user.getId(), group.getId()));
        }
    }
}
