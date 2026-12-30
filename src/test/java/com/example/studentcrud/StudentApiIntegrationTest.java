package com.example.studentcrud;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = {
    "spring.datasource.url=jdbc:h2:mem:crud_test",
    "spring.jpa.hibernate.ddl-auto=create-drop"
})
@AutoConfigureMockMvc
class StudentApiIntegrationTest {
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper mapper;

    @Test
    void studentLifecycle() throws Exception {
        mvc.perform(get("/index.html")).andExpect(status().isOk());
        String api = "/api/students";
        Student student = new Student("Demo Student", "demo@example.com", "EXTC");
        String created = mvc.perform(post(api).contentType("application/json")
                .content(mapper.writeValueAsBytes(student)))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.id").isNumber())
            .andReturn().getResponse().getContentAsString();

        String item = api + "/" + mapper.readTree(created).get("id").asLong();
        mvc.perform(get(item)).andExpect(status().isOk())
            .andExpect(jsonPath("$.course").value("EXTC"));
        student.setCourse("Java");
        mvc.perform(put(item).contentType("application/json")
                .content(mapper.writeValueAsBytes(student)))
            .andExpect(status().isOk());
        mvc.perform(get(item)).andExpect(jsonPath("$.course").value("Java"));
        mvc.perform(delete(item)).andExpect(status().isNoContent());
        mvc.perform(get(item)).andExpect(status().isNotFound());
    }
}
