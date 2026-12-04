package com.company.hrmanagementsystem.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@TestMethodOrder(MethodOrderer.MethodName.class)
@Sql(scripts = "classpath:sql/init-test-data.sql", executionPhase = Sql.ExecutionPhase.BEFORE_TEST_CLASS)
public class DepartmentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private String obtainAccessToken() throws Exception {
        String response = mockMvc.perform(post("/user/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"admin\",\"password\":\"password\"}"))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        JsonNode root = objectMapper.readTree(response);
        return root.get("data").get("token").asText();
    }

    @Test
    void testCreateDepartment() throws Exception {
        String token = obtainAccessToken();
        String uniqueName = "新部门-IT-" + System.currentTimeMillis();

        mockMvc.perform(post("/department")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"deptName\":\"" + uniqueName + "\",\"phone\":\"123456\",\"address\":\"科技园A座\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.deptName").value(uniqueName));
    }

    @Test
    void testDeleteDepartment() throws Exception {
        String token = obtainAccessToken();

        String listResponse = mockMvc.perform(get("/department/list")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        JsonNode listRoot = objectMapper.readTree(listResponse);
        JsonNode departments = listRoot.get("data");
        long targetId = -1;
        if (departments.isArray()) {
            for (JsonNode dept : departments) {
                if ("测试部门".equals(dept.get("deptName").asText())) {
                    targetId = dept.get("id").asLong();
                    break;
                }
            }
        }

        if (targetId == -1) {
            String fallbackName = "待删除部门-" + System.currentTimeMillis();
            mockMvc.perform(post("/department")
                            .header("Authorization", "Bearer " + token)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"deptName\":\"" + fallbackName + "\"}"))
                    .andExpect(status().isOk());

            listResponse = mockMvc.perform(get("/department/list")
                            .header("Authorization", "Bearer " + token))
                    .andReturn()
                    .getResponse()
                    .getContentAsString();

            listRoot = objectMapper.readTree(listResponse);
            departments = listRoot.get("data");
            if (departments.isArray()) {
                for (JsonNode dept : departments) {
                    if (fallbackName.equals(dept.get("deptName").asText())) {
                        targetId = dept.get("id").asLong();
                        break;
                    }
                }
            }
        }

        if (targetId > 0) {
            mockMvc.perform(delete("/department/{id}", targetId)
                            .header("Authorization", "Bearer " + token))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.code").value(200));
        }
    }

    @Test
    void testListDepartments() throws Exception {
        String token = obtainAccessToken();

        mockMvc.perform(get("/department/list")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").isArray());
    }
}
