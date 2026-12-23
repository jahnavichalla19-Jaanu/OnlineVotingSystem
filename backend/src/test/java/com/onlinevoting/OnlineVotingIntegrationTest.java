package com.onlinevoting;

import com.onlinevoting.config.SessionKeys;
import com.onlinevoting.entity.Candidate;
import com.onlinevoting.entity.Election;
import com.onlinevoting.entity.Voter;
import com.onlinevoting.repository.CandidateRepository;
import com.onlinevoting.repository.ElectionRepository;
import com.onlinevoting.repository.VoteRepository;
import com.onlinevoting.repository.VoterRepository;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.TestMethodOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class OnlineVotingIntegrationTest {

    private static final String TEST_VOTER_REG_ID = "TEST_VOTER_QA";
    private static final String TEST_VOTER_AADHAAR = "999900001111";
    private static final String TEST_VOTER_NAME = "TEST_VOTER_QA User";
    private static final String TEST_VOTER_EMAIL = "test_voter_qa@example.invalid";
    private static final String TEST_VOTER_MOBILE = "9999001111";
    private static final String TEST_VOTER_PASSWORD = getEnvOrDefault("TEST_VOTER_PASSWORD", "QaVoter#2026!");

    private static final String TEST_ELECTION_NAME = "TEST_ELECTION_QA";
    private static final String TEST_CAND_NAME = "TEST_CAND_QA";

    // Tiny valid 1x1 transparent PNG in base64
    private static final String TINY_PNG_DATA_URL =
            "data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAQAAAC1HAwCAAAAC0lEQVR42mNkYAAAAAYAAjCB0C8AAAAASUVORK5CYII=";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private VoterRepository voterRepository;

    @Autowired
    private ElectionRepository electionRepository;

    @Autowired
    private CandidateRepository candidateRepository;

    @Autowired
    private VoteRepository voteRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private MockHttpSession voterSession;
    private MockHttpSession adminSession;
    private Integer testElectionId;
    private Integer testCandidateId;
    private Integer testVoterId;

    private static String getEnvOrDefault(String name, String fallback) {
        String val = System.getenv(name);
        return (val != null && !val.isBlank()) ? val : fallback;
    }

    private String getAdminRegId() {
        String val = System.getenv("ADMIN_REGISTRATION_ID");
        assertNotNull(val, "ADMIN_REGISTRATION_ID environment variable must be set");
        assertFalse(val.isBlank(), "ADMIN_REGISTRATION_ID environment variable must not be blank");
        return val;
    }

    private String getAdminPassword() {
        String val = System.getenv("ADMIN_PASSWORD");
        assertNotNull(val, "ADMIN_PASSWORD environment variable must be set");
        assertFalse(val.isBlank(), "ADMIN_PASSWORD environment variable must not be blank");
        return val;
    }

    @Test
    @Order(1)
    void testPublicPages() throws Exception {
        String[] publicPaths = {"/", "/login", "/register", "/elections", "/results"};
        for (String path : publicPaths) {
            MvcResult result = mockMvc.perform(get(path))
                    .andExpect(status().isOk())
                    .andReturn();
            String html = result.getResponse().getContentAsString();
            assertFalse(html.contains("Whitelabel Error Page"), "Whitelabel error on " + path);
            assertFalse(html.contains("TemplateProcessingException"), "Thymeleaf error on " + path);
        }
    }

    @Test
    @Order(2)
    void testVoterRegistrationAndDuplicateRejected() throws Exception {
        Optional<Voter> existing = voterRepository.findByRegistrationId(TEST_VOTER_REG_ID);
        if (existing.isEmpty()) {
            mockMvc.perform(post("/register")
                            .with(csrf())
                            .param("registrationId", TEST_VOTER_REG_ID)
                            .param("aadhaarNumber", TEST_VOTER_AADHAAR)
                            .param("fullName", TEST_VOTER_NAME)
                            .param("gender", "Other")
                            .param("dob", "1995-05-15")
                            .param("mobile", TEST_VOTER_MOBILE)
                            .param("email", TEST_VOTER_EMAIL)
                            .param("address", "123 QA Street")
                            .param("constituency", "TEST_CONSTITUENCY")
                            .param("password", TEST_VOTER_PASSWORD)
                            .param("confirmPassword", TEST_VOTER_PASSWORD))
                    .andExpect(status().is3xxRedirection())
                    .andExpect(redirectedUrl("/login?registered=true"));
        }

        Voter savedVoter = voterRepository.findByRegistrationId(TEST_VOTER_REG_ID)
                .orElseThrow(() -> new AssertionError("TEST_VOTER_QA not found in DB after registration"));
        testVoterId = savedVoter.getVoterId();

        assertTrue(savedVoter.getPassword().startsWith("$2"),
                "Password must be BCrypt-hashed, got prefix: " + savedVoter.getPassword().substring(0, Math.min(4, savedVoter.getPassword().length())));
        assertTrue(passwordEncoder.matches(TEST_VOTER_PASSWORD, savedVoter.getPassword()),
                "BCrypt hash must match registered password");

        // Duplicate registration must be rejected
        mockMvc.perform(post("/register")
                        .with(csrf())
                        .param("registrationId", TEST_VOTER_REG_ID)
                        .param("aadhaarNumber", TEST_VOTER_AADHAAR)
                        .param("fullName", TEST_VOTER_NAME)
                        .param("gender", "Other")
                        .param("dob", "1995-05-15")
                        .param("mobile", TEST_VOTER_MOBILE)
                        .param("email", TEST_VOTER_EMAIL)
                        .param("address", "123 QA Street")
                        .param("constituency", "TEST_CONSTITUENCY")
                        .param("password", TEST_VOTER_PASSWORD)
                        .param("confirmPassword", TEST_VOTER_PASSWORD))
                .andExpect(status().isOk())
                .andExpect(view().name("register"))
                .andExpect(content().string(containsString("already registered")));
    }

    @Test
    @Order(3)
    void testWrongPasswordRejected() throws Exception {
        mockMvc.perform(post("/login")
                        .with(csrf())
                        .param("registrationId", TEST_VOTER_REG_ID)
                        .param("password", "CompletelyWrongPassword!"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?error=true"));
    }

    @Test
    @Order(4)
    void testVoterLoginAndSkippingOtpBlocked() throws Exception {
        MvcResult loginResult = mockMvc.perform(post("/login")
                        .with(csrf())
                        .param("registrationId", TEST_VOTER_REG_ID)
                        .param("password", TEST_VOTER_PASSWORD))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/otp"))
                .andReturn();

        voterSession = (MockHttpSession) loginResult.getRequest().getSession(false);
        assertNotNull(voterSession, "Voter session must exist after login");
        assertEquals(Boolean.FALSE, voterSession.getAttribute(SessionKeys.OTP_VERIFIED));
        assertNotNull(voterSession.getAttribute(SessionKeys.OTP_CODE));

        String[] protectedVoterPaths = {"/voter/dashboard", "/vote", "/voter/profile", "/voter/history", "/face"};
        for (String path : protectedVoterPaths) {
            mockMvc.perform(get(path).session(voterSession))
                    .andExpect(status().is3xxRedirection())
                    .andExpect(redirectedUrl("/otp?required=true"));
        }

        // Also check GET /otp renders cleanly
        mockMvc.perform(get("/otp").session(voterSession))
                .andExpect(status().isOk());
    }

    @Test
    @Order(5)
    void testWrongOtpAndMaxAttemptsAndResendAndValidOtp() throws Exception {
        assertNotNull(voterSession);

        String realOtp = (String) voterSession.getAttribute(SessionKeys.OTP_CODE);
        String wrongOtp = "000000".equals(realOtp) ? "111111" : "000000";

        // Attempt 1: invalid
        mockMvc.perform(post("/otp/verify").session(voterSession).with(csrf()).param("otp", wrongOtp))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/otp?error=invalid"));

        // Attempt 2: invalid
        mockMvc.perform(post("/otp/verify").session(voterSession).with(csrf()).param("otp", wrongOtp))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/otp?error=invalid"));

        // Attempt 3: max_attempts
        mockMvc.perform(post("/otp/verify").session(voterSession).with(csrf()).param("otp", wrongOtp))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/otp?error=max_attempts"));

        // Resend OTP generates fresh OTP with 0 attempts and ~2-min expiry
        long beforeResend = System.currentTimeMillis();
        MvcResult resendResult = mockMvc.perform(post("/otp/resend").session(voterSession).with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andReturn();
        String resendRedirect = resendResult.getResponse().getRedirectedUrl();
        assertTrue("/otp?resent=true".equals(resendRedirect) || "/otp?error=mail_failed".equals(resendRedirect),
                "Unexpected resend redirect: " + resendRedirect);

        String freshOtp = (String) voterSession.getAttribute(SessionKeys.OTP_CODE);
        Integer attemptsAfterResend = (Integer) voterSession.getAttribute(SessionKeys.OTP_ATTEMPTS);
        Long expiresAt = (Long) voterSession.getAttribute(SessionKeys.OTP_EXPIRES_AT);

        assertNotNull(freshOtp, "Fresh OTP must be stored in session after resend");
        assertEquals(6, freshOtp.length(), "OTP must be 6 digits");
        assertEquals(0, attemptsAfterResend, "OTP attempts must reset to 0 after resend");
        assertNotNull(expiresAt, "OTP expiry must be set");
        long remainingMs = expiresAt - beforeResend;
        assertTrue(remainingMs >= 110_000L && remainingMs <= 130_000L,
                "OTP expiry should be ~2 minutes (120s), got " + remainingMs + "ms");

        // Verify with valid OTP from MockHttpSession
        mockMvc.perform(post("/otp/verify").session(voterSession).with(csrf()).param("otp", freshOtp))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/voter/dashboard"));

        assertEquals(Boolean.TRUE, voterSession.getAttribute(SessionKeys.OTP_VERIFIED));
    }

    @Test
    @Order(6)
    void testVoterPagesAfterOtp() throws Exception {
        assertNotNull(voterSession);
        String[] voterPaths = {"/voter/dashboard", "/voter/profile", "/vote", "/voter/history", "/face"};
        for (String path : voterPaths) {
            MvcResult result = mockMvc.perform(get(path).session(voterSession))
                    .andExpect(status().isOk())
                    .andReturn();
            String html = result.getResponse().getContentAsString();
            assertFalse(html.contains("Whitelabel Error Page"), "Whitelabel error on " + path);
            assertFalse(html.contains("TemplateProcessingException"), "Thymeleaf error on " + path);
        }
    }

    @Test
    @Order(7)
    void testAdminLoginPagesAndCreateElectionAndCandidate() throws Exception {
        MvcResult loginResult = mockMvc.perform(post("/login")
                        .with(csrf())
                        .param("registrationId", getAdminRegId())
                        .param("password", getAdminPassword()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/dashboard"))
                .andReturn();

        adminSession = (MockHttpSession) loginResult.getRequest().getSession(false);
        assertNotNull(adminSession, "Admin session must exist after login");

        String[] adminPaths = {
                "/admin/dashboard",
                "/admin/elections",
                "/admin/elections/new",
                "/admin/results",
                "/admin/parties",
                "/admin/candidates/new",
                "/admin/voters",
                "/admin/audit-logs"
        };
        for (String path : adminPaths) {
            MvcResult result = mockMvc.perform(get(path).session(adminSession))
                    .andExpect(status().isOk())
                    .andReturn();
            String html = result.getResponse().getContentAsString();
            assertFalse(html.contains("Whitelabel Error Page"), "Whitelabel error on " + path);
            assertFalse(html.contains("TemplateProcessingException"), "Thymeleaf error on " + path);
        }

        // Create TEST_ELECTION_QA (Active)
        Optional<Election> existingElection = electionRepository.findAll().stream()
                .filter(e -> TEST_ELECTION_NAME.equals(e.getElectionName()))
                .findFirst();

        if (existingElection.isEmpty()) {
            mockMvc.perform(post("/admin/elections/new")
                            .session(adminSession)
                            .with(csrf())
                            .param("electionName", TEST_ELECTION_NAME)
                            .param("electionType", "General")
                            .param("constituency", "TEST_CONSTITUENCY")
                            .param("startDate", LocalDate.now().toString())
                            .param("endDate", LocalDate.now().plusDays(7).toString())
                            .param("status", "Active"))
                    .andExpect(status().is3xxRedirection())
                    .andExpect(redirectedUrl("/admin/elections?created=true"));
        }

        Election testElection = electionRepository.findAll().stream()
                .filter(e -> TEST_ELECTION_NAME.equals(e.getElectionName()))
                .findFirst()
                .orElseThrow(() -> new AssertionError("TEST_ELECTION_QA not found in DB"));
        testElectionId = testElection.getElectionId();

        // Create TEST_CAND_QA
        List<Candidate> existingCandidates = candidateRepository.findByElectionId(testElectionId);
        Optional<Candidate> existingCand = existingCandidates.stream()
                .filter(c -> TEST_CAND_NAME.equals(c.getFullName()))
                .findFirst();

        if (existingCand.isEmpty()) {
            mockMvc.perform(post("/admin/candidates/new")
                            .session(adminSession)
                            .with(csrf())
                            .param("electionId", String.valueOf(testElectionId))
                            .param("fullName", TEST_CAND_NAME)
                            .param("gender", "Other")
                            .param("dob", "1985-01-10")
                            .param("partyName", "TEST_PARTY_QA")
                            .param("qualification", "QA Certified")
                            .param("manifesto", "Test manifesto")
                            .param("constituency", "TEST_CONSTITUENCY"))
                    .andExpect(status().is3xxRedirection())
                    .andExpect(redirectedUrl("/admin/candidates/new?created=true"));
        }

        Candidate testCandidate = candidateRepository.findByElectionId(testElectionId).stream()
                .filter(c -> TEST_CAND_NAME.equals(c.getFullName()))
                .findFirst()
                .orElseThrow(() -> new AssertionError("TEST_CAND_QA not found in DB"));
        testCandidateId = testCandidate.getCandidateId();

        // Verify unpublished results page renders cleanly (HTTP 200) and does NOT leak vote counts
        if (testElection.getResultsPublished() == null || testElection.getResultsPublished() != 1) {
            mockMvc.perform(get("/results/" + testElectionId))
                    .andExpect(status().isOk())
                    .andExpect(content().string(containsString("Results Not Published Yet")))
                    .andExpect(content().string(not(containsString(TEST_CAND_NAME))));
        } else {
            // Also verify not-found branch renders cleanly without Thymeleaf error
            mockMvc.perform(get("/results/999999"))
                    .andExpect(status().isOk())
                    .andExpect(content().string(containsString("Election Not Found")));
        }
    }

    @Test
    @Order(8)
    void testVotingAndDuplicateVoteBlocked() throws Exception {
        assertNotNull(voterSession);
        assertNotNull(testElectionId);
        assertNotNull(testCandidateId);
        assertNotNull(testVoterId);

        boolean alreadyVoted = voteRepository.existsByVoterIdAndElectionId(testVoterId, testElectionId);
        if (!alreadyVoted) {
            // First vote succeeds
            MvcResult voteResult = mockMvc.perform(post("/vote/cast")
                            .session(voterSession)
                            .with(csrf())
                            .param("candidateId", String.valueOf(testCandidateId))
                            .param("electionId", String.valueOf(testElectionId)))
                    .andExpect(status().is3xxRedirection())
                    .andReturn();
            String voteRedirect = voteResult.getResponse().getRedirectedUrl();
            assertNotNull(voteRedirect);
            assertTrue(voteRedirect.startsWith("/vote/success"),
                    "Expected redirect to /vote/success, got " + voteRedirect);

            mockMvc.perform(get(voteRedirect).session(voterSession))
                    .andExpect(status().isOk());
        }

        // Second vote for same election is blocked
        mockMvc.perform(post("/vote/cast")
                        .session(voterSession)
                        .with(csrf())
                        .param("candidateId", String.valueOf(testCandidateId))
                        .param("electionId", String.valueOf(testElectionId)))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/vote?error=already_voted"));

        long rowsForVoterInElection = voteRepository.findByVoterIdOrderByVoteTimeDesc(testVoterId).stream()
                .filter(v -> testElectionId.equals(v.getElectionId()))
                .count();
        assertEquals(1L, rowsForVoterInElection,
                "Exactly 1 vote row must exist for (voterId, electionId)");
    }

    @Test
    @Order(9)
    void testVoterBlockedFromAdminPages() throws Exception {
        assertNotNull(voterSession);
        String[] adminPaths = {
                "/admin/dashboard",
                "/admin/elections",
                "/admin/voters",
                "/admin/results",
                "/admin/audit-logs"
        };
        for (String path : adminPaths) {
            mockMvc.perform(get(path).session(voterSession))
                    .andExpect(status().isForbidden());
        }
    }

    @Test
    @Order(10)
    void testAdminPublishResultsAndVerifyCount() throws Exception {
        assertNotNull(adminSession);
        assertNotNull(testElectionId);

        mockMvc.perform(post("/admin/results/" + testElectionId + "/publish")
                        .session(adminSession)
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/results?published=true"));

        MvcResult resultPage = mockMvc.perform(get("/results/" + testElectionId))
                .andExpect(status().isOk())
                .andReturn();
        String html = resultPage.getResponse().getContentAsString();
        assertTrue(html.contains(TEST_CAND_NAME), "Published results must show TEST_CAND_QA");
        assertTrue(html.contains(">1<") || html.contains("1 vote") || html.contains(" 1 "),
                "Published results must show count = 1");
    }

    @Test
    @Order(11)
    void testFaceVerificationSaveAndStatus() throws Exception {
        assertNotNull(voterSession);

        String jsonBody = "{\"image\":\"" + TINY_PNG_DATA_URL + "\"}";
        mockMvc.perform(post("/face/save")
                        .session(voterSession)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ok"));

        mockMvc.perform(get("/face/status").session(voterSession))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.verified").value(true))
                .andExpect(jsonPath("$.hasFaceData").value(true));
    }

    @Test
    @Order(12)
    void testLogout() throws Exception {
        assertNotNull(voterSession);

        mockMvc.perform(post("/logout").session(voterSession).with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?logout=true"));

        assertTrue(voterSession.isInvalid(), "Session must be invalidated after logout");
    }
}
