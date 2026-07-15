package com.example.task2.controller;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

@SpringBootTest
class StudentControllerIntegrationTest {

    private MockMvc mockMvc;

    @Autowired
    private WebApplicationContext webApplicationContext;

    @org.junit.jupiter.api.BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build();
    }

    @Test
    void shouldCreateGetUpdateSearchAndDeleteStudent() throws Exception {
        String createBody = """
                {
                  "firstName": "Ava",
                  "lastName": "Patel",
                  "email": "ava.patel@example.com",
                  "age": 20,
                  "grade": "B"
                }
                """;

        String createdResponse = mockMvc.perform(post("/api/students")
                .contentType(MediaType.APPLICATION_JSON)
                .content(createBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.firstName").value("Ava"))
                .andReturn()
                .getResponse()
                .getContentAsString();

        Long id = JsonIdExtractor.extract(createdResponse);

        mockMvc.perform(get("/api/students/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("ava.patel@example.com"));

        mockMvc.perform(get("/api/students").param("grade", "B"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));

        mockMvc.perform(get("/api/students/search").param("name", "Ava"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));

        String updateBody = """
                {
                  "firstName": "Ava",
                  "lastName": "Patel",
                  "email": "ava.patel@example.com",
                  "age": 21,
                  "grade": "A"
                }
                """;

        mockMvc.perform(put("/api/students/{id}", id)
                .contentType(MediaType.APPLICATION_JSON)
                .content(updateBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.age").value(21))
                .andExpect(jsonPath("$.grade").value("A"));

        mockMvc.perform(delete("/api/students/{id}", id))
                .andExpect(status().isNoContent())
                .andExpect(content().string(""));

        mockMvc.perform(get("/api/students/{id}", id))
                .andExpect(status().isNotFound());
    }

    private static final class JsonIdExtractor {

        private JsonIdExtractor() {
        }

        static Long extract(String json) {
            int start = json.indexOf("\"id\":") + 5;
            int end = json.indexOf(',', start);
            return Long.valueOf(json.substring(start, end).trim());
        }
    }
}
