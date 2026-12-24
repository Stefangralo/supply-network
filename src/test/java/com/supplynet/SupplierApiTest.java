package com.supplynet;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;

class SupplierApiTest extends ApiTest {

    @Test
    void lifecycle() throws Exception {
        long id = create("/api/suppliers", supplier("SUP-1", "es"));
        get("/api/suppliers/" + id).andExpect(jsonPath("$.country").value("ES"));

        put("/api/suppliers/" + id, version(0, supplier("SUP-1", "FR")))
                .andExpect(status().isOk()).andExpect(jsonPath("$.country").value("FR"));

        delete("/api/suppliers/" + id).andExpect(status().isNoContent());
        get("/api/suppliers/" + id).andExpect(status().isNotFound());
    }

    @Test
    void rejectsWrongData() throws Exception {
        post("/api/suppliers", supplier("SUP-1", "XX"))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.code").value("UNKNOWN_COUNTRY"));
        post("/api/suppliers", supplier("with spaces", "ES"))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.code").value("INVALID_CODE"));
        post("/api/suppliers", supplier("SUP-1", "ES").replace("Vineyards", "  "))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.violations[0].field").value("name"));
        post("/api/suppliers", "{}")
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.code").value("INVALID_FIELDS"));
    }

    private static String supplier(String code, String country) {
        return """
                {"code": "%s", "name": "Vineyards", "country": "%s", "email": "orders@example.com", "active": true}"""
                .formatted(code, country);
    }
}
