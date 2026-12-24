package com.supplynet;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.request;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

/** Goes through HTTP to a real PostgreSQL. Each test starts with empty tables. */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
abstract class ApiTest {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private JdbcTemplate jdbc;

    @BeforeEach
    void emptyTables() {
        jdbc.execute("truncate product, supplier, site restart identity cascade");
    }

    ResultActions get(String path) throws Exception {
        return mvc.perform(request(HttpMethod.GET, path));
    }

    ResultActions post(String path, String body) throws Exception {
        return mvc.perform(request(HttpMethod.POST, path).contentType(MediaType.APPLICATION_JSON).content(body));
    }

    ResultActions put(String path, String body) throws Exception {
        return mvc.perform(request(HttpMethod.PUT, path).contentType(MediaType.APPLICATION_JSON).content(body));
    }

    ResultActions delete(String path) throws Exception {
        return mvc.perform(request(HttpMethod.DELETE, path));
    }

    long create(String path, String body) throws Exception {
        String json = post(path, body).andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        return JsonPath.parse(json).read("$.id", Long.class);
    }
}
