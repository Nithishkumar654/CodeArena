package com.dev.codearena.controllers;

import com.dev.codearena.config.SecurityConfig;
import com.dev.codearena.dto.submission.SubmissionResponseSlice;
import com.dev.codearena.dto.submission.SubmissionSummarySlice;
import com.dev.codearena.models.Problem;
import com.dev.codearena.models.enums.Difficulty;
import com.dev.codearena.security.CustomAccessDeniedHandler;
import com.dev.codearena.security.CustomAuthenticationEntryPoint;
import com.dev.codearena.services.ProblemService;
import com.dev.codearena.services.SubmissionService;
import com.dev.codearena.services.TestCaseService;
import org.junit.jupiter.api.MediaType;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.Page;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;


@WebMvcTest({ProblemController.class, SubmissionController.class})
@Import({SecurityConfig.class, CustomAuthenticationEntryPoint.class, CustomAccessDeniedHandler.class})
class SecurityAccessTest {
    @Autowired
    private MockMvc mockMvc;
    @MockitoBean
    private ProblemService problemService;
    @MockitoBean
    private SubmissionService submissionService;
    @MockitoBean
    private TestCaseService testCaseService;
    @MockitoBean
    private UserDetailsService userDetailsService;

    @Test
    void publicProblemAndUserSubmissionListEndpointsPermitUnauthenticatedGets() throws Exception {
        when(problemService.findAllProblems(null,
                null,
                0,
                50)).thenReturn(Page.empty());
        when(problemService.findBySlug("two-sum")).thenReturn(Problem.builder()
                                                                     .slug("two-sum")
                                                                     .build());
        when(testCaseService.getSampleCases("two-sum")).thenReturn(List.of());
        when(submissionService.getUserSubmissionSummaries("bob",
                null,
                10))
                .thenReturn(new SubmissionSummarySlice(List.of(),
                        null,
                        false));

        mockMvc.perform(get("/api/problems"))
               .andExpect(status().isOk());
        mockMvc.perform(get("/api/problems/two-sum"))
               .andExpect(status().isOk());
        mockMvc.perform(get("/api/problems/two-sum/samples"))
               .andExpect(status().isOk());
        mockMvc.perform(get("/api/submissions/users/bob"))
               .andExpect(status().isOk());
    }

    @Test
    void submissionDetailAndResultsRequireAuthentication() throws Exception {
        mockMvc.perform(get("/api/submissions/1"))
               .andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/submissions/1/results"))
               .andExpect(status().isUnauthorized());
        mockMvc.perform(post("/api/problems/two-sum/submission")
                       .contentType(String.valueOf(MediaType.APPLICATION_JSON))
                       .content("{\"code\":\"print(1)\",\"language\":\"PYTHON\"}"))
               .andExpect(status().isUnauthorized());
    }

    @Test
    void createProblemRequiresAdminRole() throws Exception {
        String body = """
                {
                  "title": "Two Sum",
                  "description": "Find two numbers",
                  "constraints": "n <= 10^5",
                  "difficulty": "EASY",
                  "timeLimitMs": 2000,
                  "memoryLimitMb": 256
                }
                """;

        mockMvc.perform(post("/api/problems")
                       .contentType(String.valueOf(MediaType.APPLICATION_JSON))
                       .content(body))
               .andExpect(status().isUnauthorized());

        mockMvc.perform(post("/api/problems")
                       .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_USER")))
                       .contentType(String.valueOf(MediaType.APPLICATION_JSON))
                       .content(body))
               .andExpect(status().isForbidden());

        when(problemService.createProblem(anyString(),
                anyString(),
                anyString(),
                any(),
                any(),
                any(),
                eq(Difficulty.EASY),
                eq(2000),
                eq(256)))
                .thenReturn(Problem.builder()
                                   .slug("two-sum")
                                   .title("Two Sum")
                                   .difficulty(Difficulty.EASY)
                                   .build());

        mockMvc.perform(post("/api/problems")
                       .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_ADMIN")))
                       .contentType(String.valueOf(MediaType.APPLICATION_JSON))
                       .content(body))
               .andExpect(status().isCreated());
    }
}
