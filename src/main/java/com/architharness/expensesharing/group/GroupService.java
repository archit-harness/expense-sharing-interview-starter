package com.architharness.expensesharing.group;

import com.architharness.expensesharing.common.ResourceNotFoundException;
import com.architharness.expensesharing.user.AppUser;
import com.architharness.expensesharing.user.UserService;
import java.util.LinkedHashSet;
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
}
