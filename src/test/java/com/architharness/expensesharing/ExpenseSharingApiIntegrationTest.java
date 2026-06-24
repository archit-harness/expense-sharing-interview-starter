package com.architharness.expensesharing;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.architharness.expensesharing.expense.ExpenseRepository;
import com.architharness.expensesharing.group.GroupRepository;
import com.architharness.expensesharing.user.UserRepository;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.MvcResult;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ExpenseSharingApiIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ExpenseRepository expenseRepository;

    @Autowired
    private GroupRepository groupRepository;

    @Autowired
    private UserRepository userRepository;

    @BeforeEach
    void setUp() {
        expenseRepository.deleteAll();
        groupRepository.deleteAll();
        userRepository.deleteAll();
    }

    @Test
    void createsAndListsUsers() throws Exception {
        createUser("Ada Lovelace", "ada@example.com")
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", Matchers.startsWith("/api/users/")))
                .andExpect(jsonPath("$.displayName").value("Ada Lovelace"))
                .andExpect(jsonPath("$.email").value("ada@example.com"));

        mockMvc.perform(get("/api/users"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].displayName").value("Ada Lovelace"));
    }

    @Test
    void rejectsDuplicateUserEmail() throws Exception {
        createUser("Ada Lovelace", "ada@example.com")
                .andExpect(status().isCreated());

        createUser("Ada Again", "ADA@example.com")
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("User email 'ada@example.com' already exists"));
    }

    @Test
    void createsAndReadsGroupWithMembers() throws Exception {
        Long adaId = createUserId("Ada Lovelace", "ada@example.com");
        Long graceId = createUserId("Grace Hopper", "grace@example.com");

        Long groupId = createGroupId("Goa Trip", adaId, graceId);

        mockMvc.perform(get("/api/groups/{id}", groupId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Goa Trip"))
                .andExpect(jsonPath("$.members", hasSize(2)));
    }

    @Test
    void rejectsDuplicateGroupMembers() throws Exception {
        Long adaId = createUserId("Ada Lovelace", "ada@example.com");

        mockMvc.perform(post("/api/groups")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Goa Trip",
                                  "memberIds": [%d, %d]
                                }
                                """.formatted(adaId, adaId)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("memberIds must not contain duplicate ids"));
    }

    @Test
    void createsAndListsExpensesForGroup() throws Exception {
        Long adaId = createUserId("Ada Lovelace", "ada@example.com");
        Long graceId = createUserId("Grace Hopper", "grace@example.com");
        Long groupId = createGroupId("Goa Trip", adaId, graceId);

        mockMvc.perform(post("/api/groups/{groupId}/expenses", groupId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "description": "Dinner",
                                  "amount": 1200,
                                  "paidByUserId": %d,
                                  "participantUserIds": [%d, %d]
                                }
                                """.formatted(adaId, adaId, graceId)))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", Matchers.startsWith("/api/groups/" + groupId + "/expenses/")))
                .andExpect(jsonPath("$.description").value("Dinner"))
                .andExpect(jsonPath("$.amount").value(1200.00))
                .andExpect(jsonPath("$.paidBy.id").value(adaId))
                .andExpect(jsonPath("$.participants", hasSize(2)));

        mockMvc.perform(get("/api/groups/{groupId}/expenses", groupId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].description").value("Dinner"));
    }

    @Test
    void rejectsExpenseWhenParticipantIsOutsideGroup() throws Exception {
        Long adaId = createUserId("Ada Lovelace", "ada@example.com");
        Long graceId = createUserId("Grace Hopper", "grace@example.com");
        Long linusId = createUserId("Linus Torvalds", "linus@example.com");
        Long groupId = createGroupId("Goa Trip", adaId, graceId);

        mockMvc.perform(post("/api/groups/{groupId}/expenses", groupId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "description": "Dinner",
                                  "amount": 1200,
                                  "paidByUserId": %d,
                                  "participantUserIds": [%d, %d]
                                }
                                """.formatted(adaId, adaId, linusId)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("User %d is not a member of group %d".formatted(linusId, groupId)));
    }

    @Test
    void validatesExpenseRequest() throws Exception {
        Long adaId = createUserId("Ada Lovelace", "ada@example.com");
        Long graceId = createUserId("Grace Hopper", "grace@example.com");
        Long groupId = createGroupId("Goa Trip", adaId, graceId);

        mockMvc.perform(post("/api/groups/{groupId}/expenses", groupId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "description": "",
                                  "amount": 0,
                                  "paidByUserId": %d,
                                  "participantUserIds": []
                                }
                                """.formatted(adaId)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Request validation failed"))
                .andExpect(jsonPath("$.fieldErrors.description").value("description is required"))
                .andExpect(jsonPath("$.fieldErrors.amount").value("amount must be at least 0.01"))
                .andExpect(jsonPath("$.fieldErrors.participantUserIds").value("participantUserIds is required"));
    }

    @Test
    void validatesExpenseAmountPrecision() throws Exception {
        Long adaId = createUserId("Ada Lovelace", "ada@example.com");
        Long graceId = createUserId("Grace Hopper", "grace@example.com");
        Long groupId = createGroupId("Goa Trip", adaId, graceId);

        mockMvc.perform(post("/api/groups/{groupId}/expenses", groupId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "description": "Dinner",
                                  "amount": 10.005,
                                  "paidByUserId": %d,
                                  "participantUserIds": [%d, %d]
                                }
                                """.formatted(adaId, adaId, graceId)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.amount").value("amount must have at most 10 integer digits and 2 decimal places"));
    }

    @Test
    void rejectsDuplicateExpenseParticipants() throws Exception {
        Long adaId = createUserId("Ada Lovelace", "ada@example.com");
        Long graceId = createUserId("Grace Hopper", "grace@example.com");
        Long groupId = createGroupId("Goa Trip", adaId, graceId);

        mockMvc.perform(post("/api/groups/{groupId}/expenses", groupId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "description": "Dinner",
                                  "amount": 1200,
                                  "paidByUserId": %d,
                                  "participantUserIds": [%d, %d]
                                }
                                """.formatted(adaId, graceId, graceId)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("participantUserIds must not contain duplicate ids"));
    }

    private Long createUserId(String displayName, String email) throws Exception {
        MvcResult result = createUser(displayName, email)
                .andExpect(status().isCreated())
                .andReturn();
        return JsonTestSupport.extractId(result);
    }

    private ResultActions createUser(String displayName, String email) throws Exception {
        return mockMvc.perform(post("/api/users")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                          "displayName": "%s",
                          "email": "%s"
                        }
                        """.formatted(displayName, email)));
    }

    private Long createGroupId(String name, Long... memberIds) throws Exception {
        String memberJson = java.util.Arrays.stream(memberIds)
                .map(String::valueOf)
                .collect(java.util.stream.Collectors.joining(", "));

        MvcResult result = mockMvc.perform(post("/api/groups")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "%s",
                                  "memberIds": [%s]
                                }
                                """.formatted(name, memberJson)))
                .andExpect(status().isCreated())
                .andReturn();
        return JsonTestSupport.extractId(result);
    }
}
