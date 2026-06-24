package com.architharness.expensesharing.group;

import com.architharness.expensesharing.common.BadRequestException;
import com.architharness.expensesharing.common.ResourceNotFoundException;
import com.architharness.expensesharing.user.AppUser;
import com.architharness.expensesharing.user.UserService;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class GroupService {

    private final GroupRepository groupRepository;
    private final UserService userService;

    public GroupService(GroupRepository groupRepository, UserService userService) {
        this.groupRepository = groupRepository;
        this.userService = userService;
    }

    @Transactional
    public GroupResponse create(GroupRequest request) {
        ensureUniqueIds(request.memberIds(), "memberIds");
        Set<AppUser> members = new LinkedHashSet<>();
        for (Long memberId : request.memberIds()) {
            members.add(userService.getEntity(memberId));
        }

        ExpenseGroup group = new ExpenseGroup(request.name().trim(), members);
        return GroupResponse.from(groupRepository.save(group));
    }

    @Transactional(readOnly = true)
    public GroupResponse get(Long id) {
        return GroupResponse.from(getEntity(id));
    }

    @Transactional(readOnly = true)
    public ExpenseGroup getEntity(Long id) {
        return groupRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Group %d was not found".formatted(id)));
    }

    private static void ensureUniqueIds(List<Long> ids, String fieldName) {
        Set<Long> uniqueIds = new LinkedHashSet<>(ids);
        if (uniqueIds.size() != ids.size()) {
            throw new BadRequestException("%s must not contain duplicate ids".formatted(fieldName));
        }
    }
}
