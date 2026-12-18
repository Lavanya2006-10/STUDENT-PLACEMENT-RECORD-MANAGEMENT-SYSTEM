package com.placement;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.time.LocalDate;
import java.util.Map;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class PlacementSystemIntegrationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private String loginAndGetToken(String identifier, String password) throws Exception {
        MvcResult res = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "identifier", identifier,
                                "password", password))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andReturn();
        JsonNode node = objectMapper.readTree(res.getResponse().getContentAsString());
        return node.get("token").asText();
    }

    @Test
    void healthAndAuthFlowWork() throws Exception {
        mockMvc.perform(get("/api/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"));

        String adminToken = loginAndGetToken("admin@college.edu", "Admin@123");
        mockMvc.perform(get("/api/auth/me")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.role").value("ADMIN"));

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "identifier", "admin@college.edu",
                                "password", "WrongPass"))))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void duplicateStudentRegistrationIsPrevented() throws Exception {
        Map<String, Object> duplicatePayload = Map.ofEntries(
                Map.entry("registerNumber", "24CSR001"),
                Map.entry("name", "Duplicate Student"),
                Map.entry("email", "unique.dup@college.edu"),
                Map.entry("password", "Student@123"),
                Map.entry("phone", "9876500001"),
                Map.entry("departmentId", 1),
                Map.entry("yearOfStudy", 4),
                Map.entry("cgpa", 8.0),
                Map.entry("tenthPercentage", 90.0),
                Map.entry("twelfthPercentage", 88.0),
                Map.entry("backlogCount", 0),
                Map.entry("graduationYear", 2027),
                Map.entry("skills", "Java")
        );
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(duplicatePayload)))
                .andExpect(status().isConflict());
    }

    @Test
    void roleBasedAuthorizationAndAuditLogsWork() throws Exception {
        String studentToken = loginAndGetToken("student3@college.edu", "Student@123");
        String adminToken = loginAndGetToken("admin@college.edu", "Admin@123");

        mockMvc.perform(get("/api/audit-logs")
                        .header("Authorization", "Bearer " + studentToken))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/api/students")
                        .header("Authorization", "Bearer " + studentToken))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/api/audit-logs")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(greaterThan(0))));
    }

    @Test
    void analyticsAndExportsProduceValidFiles() throws Exception {
        String officerToken = loginAndGetToken("officer@college.edu", "Officer@123");

        mockMvc.perform(get("/api/analytics/dashboard")
                        .header("Authorization", "Bearer " + officerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalStudents", greaterThanOrEqualTo(12)))
                .andExpect(jsonPath("$.departmentStats", hasSize(greaterThanOrEqualTo(6))))
                .andExpect(jsonPath("$.yearlyStats", hasSize(greaterThanOrEqualTo(2))));

        mockMvc.perform(get("/api/students/export/excel")
                        .header("Authorization", "Bearer " + officerToken))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Disposition", containsString("student_records.xlsx")));

        mockMvc.perform(get("/api/students/export/pdf")
                        .header("Authorization", "Bearer " + officerToken))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_PDF));

        mockMvc.perform(get("/api/analytics/export/pdf")
                        .header("Authorization", "Bearer " + officerToken))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_PDF));
    }

    @Test
    void endToEndEligibilityApplicationInterviewAndOfferFlow() throws Exception {
        String officerToken = loginAndGetToken("officer@college.edu", "Officer@123");
        // student7 has CGPA 6.40 and 2 backlogs; student8 has CGPA 7.20 and 0 backlogs
        String ineligibleStudentToken = loginAndGetToken("student7@college.edu", "Student@123");
        String eligibleStudentToken = loginAndGetToken("student8@college.edu", "Student@123");

        // 1. Officer creates company requiring CGPA >= 7.0 and maxBacklogs = 0
        MvcResult compRes = mockMvc.perform(post("/api/companies")
                        .header("Authorization", "Bearer " + officerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.ofEntries(
                                Map.entry("name", "Caterpillar Tech"),
                                Map.entry("industry", "Manufacturing Tech"),
                                Map.entry("website", "https://caterpillar.com"),
                                Map.entry("hrName", "Meena K"),
                                Map.entry("hrEmail", "hr@cat.com"),
                                Map.entry("hrPhone", "9876540000"),
                                Map.entry("jobRole", "Software & CAD Engineer"),
                                Map.entry("jobDescription", "Simulation & backend tools"),
                                Map.entry("salaryPackageLpa", 9.0),
                                Map.entry("jobLocation", "Chennai"),
                                Map.entry("requiredSkills", "Python, Java, CAD"),
                                Map.entry("minCgpa", 7.0),
                                Map.entry("maxBacklogs", 0),
                                Map.entry("applicationDeadline", LocalDate.now().plusDays(15).toString()),
                                Map.entry("active", true)
                        ))))
                .andExpect(status().isCreated())
                .andReturn();
        long companyId = objectMapper.readTree(compRes.getResponse().getContentAsString()).get("id").asLong();

        // 2. Officer creates placement drive
        MvcResult driveRes = mockMvc.perform(post("/api/drives")
                        .header("Authorization", "Bearer " + officerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "driveName", "Caterpillar Campus Drive 2027",
                                "academicYear", "2026-2027",
                                "companyId", companyId,
                                "driveDate", LocalDate.now().plusDays(10).toString(),
                                "venue", "Main Auditorium",
                                "mode", "ON_CAMPUS",
                                "status", "ONGOING"
                        ))))
                .andExpect(status().isCreated())
                .andReturn();
        long driveId = objectMapper.readTree(driveRes.getResponse().getContentAsString()).get("id").asLong();

        // 3. Ineligible student cannot apply
        mockMvc.perform(post("/api/applications")
                        .header("Authorization", "Bearer " + ineligibleStudentToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("driveId", driveId))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message", containsString("Not eligible")));

        // 4. Eligible student uploads resume & applies
        MvcResult meRes = mockMvc.perform(get("/api/students/me")
                        .header("Authorization", "Bearer " + eligibleStudentToken))
                .andExpect(status().isOk())
                .andReturn();
        long student8Id = objectMapper.readTree(meRes.getResponse().getContentAsString()).get("id").asLong();

        MockMultipartFile resumeFile = new MockMultipartFile(
                "file", "sanjay_resume.pdf", "application/pdf", "%PDF-1.4 sample resume".getBytes());
        mockMvc.perform(multipart("/api/students/" + student8Id + "/resumes")
                        .file(resumeFile)
                        .header("Authorization", "Bearer " + eligibleStudentToken))
                .andExpect(status().isCreated());

        MvcResult appRes = mockMvc.perform(post("/api/applications")
                        .header("Authorization", "Bearer " + eligibleStudentToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("driveId", driveId))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("APPLIED"))
                .andReturn();
        long appId = objectMapper.readTree(appRes.getResponse().getContentAsString()).get("id").asLong();

        // 5. Officer updates interview round & selects student
        mockMvc.perform(put("/api/applications/" + appId + "/rounds")
                        .header("Authorization", "Bearer " + officerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "roundType", "APTITUDE",
                                "roundName", "Online Engineering Test",
                                "score", 88,
                                "maxScore", 100,
                                "result", "CLEARED",
                                "feedback", "Strong analytical score"
                        ))))
                .andExpect(status().isOk());

        MvcResult selectedRes = mockMvc.perform(patch("/api/applications/" + appId + "/status")
                        .header("Authorization", "Bearer " + officerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "status", "SELECTED",
                                "remarks", "Offered full-time role"
                        ))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("SELECTED"))
                .andExpect(jsonPath("$.placementResult.packageLpa").value(9.0))
                .andReturn();

        long resultId = objectMapper.readTree(selectedRes.getResponse().getContentAsString())
                .get("placementResult").get("id").asLong();

        // 6. Student can download generated offer letter PDF
        mockMvc.perform(get("/api/files/offers/" + resultId)
                        .header("Authorization", "Bearer " + eligibleStudentToken))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_PDF));
    }
}
