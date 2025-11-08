package com.example.allocation.controller;

import com.example.allocation.dto.EnrollmentCreateDTO;
import com.example.allocation.dto.StudentCreateDTO;
import com.example.allocation.dto.CourseCreateDTO;
import com.example.allocation.entity.EnrollmentStatus;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.hamcrest.Matchers.*;

/**
 * Integration tests for the Course Allocation System.
 * Tests complete flows including waitlist promotion.
 * 
 * @author Course Allocation Team
 * @version 1.0.0
 */
@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = {
    "spring.sql.init.mode=never"
})
@Transactional
class CourseAllocationIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @DisplayName("Integration: Create student, course, and enroll successfully")
    void testCompleteEnrollmentFlow() throws Exception {
        // 1. Create a student
        StudentCreateDTO studentDTO = StudentCreateDTO.builder()
                .studentNumber("INT001")
                .firstName("Integration")
                .lastName("Test")
                .email("integration.test@university.edu")
                .maxCredits(18)
                .build();

        MvcResult studentResult = mockMvc.perform(post("/api/students")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(studentDTO)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.studentNumber").value("INT001"))
                .andReturn();

        Long studentId = objectMapper.readTree(studentResult.getResponse().getContentAsString())
                .get("id").asLong();

        // 2. Create a course
        CourseCreateDTO courseDTO = CourseCreateDTO.builder()
                .code("INT101")
                .title("Integration Testing")
                .description("A course for integration testing")
                .credits(3)
                .capacity(2)
                .schedule("Mon/Wed 10:00-11:30")
                .build();

        MvcResult courseResult = mockMvc.perform(post("/api/courses")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(courseDTO)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.code").value("INT101"))
                .andReturn();

        Long courseId = objectMapper.readTree(courseResult.getResponse().getContentAsString())
                .get("id").asLong();

        // 3. Enroll student in course
        EnrollmentCreateDTO enrollmentDTO = EnrollmentCreateDTO.builder()
                .studentId(studentId)
                .courseId(courseId)
                .build();

        mockMvc.perform(post("/api/enrollments")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(enrollmentDTO)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("ENROLLED"));

        // 4. Verify course enrollment count
        mockMvc.perform(get("/api/courses/" + courseId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.enrolledCount").value(1));

        // 5. Verify student's courses
        mockMvc.perform(get("/api/enrollments/students/" + studentId + "/courses"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].courseCode").value("INT101"));
    }

    @Test
    @DisplayName("Integration: Test waitlist and auto-promotion flow")
    void testWaitlistPromotionFlow() throws Exception {
        // 1. Create a course with capacity 2
        CourseCreateDTO courseDTO = CourseCreateDTO.builder()
                .code("WAIT101")
                .title("Waitlist Test Course")
                .credits(3)
                .capacity(2)
                .build();

        MvcResult courseResult = mockMvc.perform(post("/api/courses")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(courseDTO)))
                .andExpect(status().isCreated())
                .andReturn();

        Long courseId = objectMapper.readTree(courseResult.getResponse().getContentAsString())
                .get("id").asLong();

        // 2. Create three students
        Long[] studentIds = new Long[3];
        for (int i = 0; i < 3; i++) {
            StudentCreateDTO studentDTO = StudentCreateDTO.builder()
                    .studentNumber("WAIT00" + (i + 1))
                    .firstName("Student" + (i + 1))
                    .lastName("Waitlist")
                    .email("student" + (i + 1) + ".waitlist@university.edu")
                    .maxCredits(18)
                    .build();

            MvcResult studentResult = mockMvc.perform(post("/api/students")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(studentDTO)))
                    .andExpect(status().isCreated())
                    .andReturn();

            studentIds[i] = objectMapper.readTree(studentResult.getResponse().getContentAsString())
                    .get("id").asLong();
        }

        // 3. Enroll first two students - should be ENROLLED
        Long[] enrollmentIds = new Long[3];
        for (int i = 0; i < 2; i++) {
            EnrollmentCreateDTO enrollmentDTO = EnrollmentCreateDTO.builder()
                    .studentId(studentIds[i])
                    .courseId(courseId)
                    .build();

            MvcResult enrollResult = mockMvc.perform(post("/api/enrollments")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(enrollmentDTO)))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.status").value("ENROLLED"))
                    .andReturn();

            enrollmentIds[i] = objectMapper.readTree(enrollResult.getResponse().getContentAsString())
                    .get("id").asLong();
        }

        // 4. Enroll third student - should be WAITLISTED
        EnrollmentCreateDTO waitlistEnrollmentDTO = EnrollmentCreateDTO.builder()
                .studentId(studentIds[2])
                .courseId(courseId)
                .build();

        MvcResult waitlistResult = mockMvc.perform(post("/api/enrollments")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(waitlistEnrollmentDTO)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("WAITLISTED"))
                .andReturn();

        enrollmentIds[2] = objectMapper.readTree(waitlistResult.getResponse().getContentAsString())
                .get("id").asLong();

        // 5. Verify course has 2 enrolled and 1 waitlisted
        mockMvc.perform(get("/api/courses/" + courseId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.enrolledCount").value(2))
                .andExpect(jsonPath("$.waitlistCount").value(1));

        // 6. Drop first student's enrollment
        mockMvc.perform(delete("/api/enrollments/" + enrollmentIds[0]))
                .andExpect(status().isNoContent());

        // 7. Verify third student was promoted from waitlist
        mockMvc.perform(get("/api/enrollments/" + enrollmentIds[2]))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ENROLLED"));

        // 8. Verify course still has 2 enrolled and 0 waitlisted
        mockMvc.perform(get("/api/courses/" + courseId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.enrolledCount").value(2))
                .andExpect(jsonPath("$.waitlistCount").value(0));
    }

    @Test
    @DisplayName("Integration: Test validation errors")
    void testValidationErrors() throws Exception {
        // Test invalid email
        StudentCreateDTO invalidStudent = StudentCreateDTO.builder()
                .studentNumber("VAL001")
                .firstName("Validation")
                .lastName("Test")
                .email("invalid-email")
                .maxCredits(18)
                .build();

        mockMvc.perform(post("/api/students")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(invalidStudent)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Validation Failed"));

        // Test invalid course code
        CourseCreateDTO invalidCourse = CourseCreateDTO.builder()
                .code("invalid")
                .title("Invalid Course")
                .credits(3)
                .capacity(30)
                .build();

        mockMvc.perform(post("/api/courses")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(invalidCourse)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Validation Failed"));
    }

    @Test
    @DisplayName("Integration: Test duplicate enrollment prevention")
    void testDuplicateEnrollmentPrevention() throws Exception {
        // Create student and course
        StudentCreateDTO studentDTO = StudentCreateDTO.builder()
                .studentNumber("DUP001")
                .firstName("Duplicate")
                .lastName("Test")
                .email("duplicate.test@university.edu")
                .maxCredits(18)
                .build();

        MvcResult studentResult = mockMvc.perform(post("/api/students")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(studentDTO)))
                .andExpect(status().isCreated())
                .andReturn();

        Long studentId = objectMapper.readTree(studentResult.getResponse().getContentAsString())
                .get("id").asLong();

        CourseCreateDTO courseDTO = CourseCreateDTO.builder()
                .code("DUP101")
                .title("Duplicate Test Course")
                .credits(3)
                .capacity(30)
                .build();

        MvcResult courseResult = mockMvc.perform(post("/api/courses")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(courseDTO)))
                .andExpect(status().isCreated())
                .andReturn();

        Long courseId = objectMapper.readTree(courseResult.getResponse().getContentAsString())
                .get("id").asLong();

        // First enrollment should succeed
        EnrollmentCreateDTO enrollmentDTO = EnrollmentCreateDTO.builder()
                .studentId(studentId)
                .courseId(courseId)
                .build();

        mockMvc.perform(post("/api/enrollments")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(enrollmentDTO)))
                .andExpect(status().isCreated());

        // Second enrollment should fail
        mockMvc.perform(post("/api/enrollments")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(enrollmentDTO)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message", containsString("already enrolled")));
    }
}
