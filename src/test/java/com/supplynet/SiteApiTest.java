package com.supplynet;

import static org.hamcrest.Matchers.contains;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;

class SiteApiTest extends ApiTest {

    @Test
    void lifecycle() throws Exception {
        long id = create("/api/sites", site("ST-1", "STORE", "Europe/Madrid"));
        put("/api/sites/" + id, version(0, site("ST-1", "REGIONAL_WAREHOUSE", "Atlantic/Canary")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.type").value("REGIONAL_WAREHOUSE"))
                .andExpect(jsonPath("$.timezone").value("Atlantic/Canary"));
        delete("/api/sites/" + id).andExpect(status().isNoContent());
        get("/api/sites/" + id).andExpect(status().isNotFound());
    }

    @Test
    void listIsFilteredAndPaged() throws Exception {
        create("/api/sites", site("CW-1", "CENTRAL_WAREHOUSE", "Europe/Madrid"));
        create("/api/sites", site("ST-2", "STORE", "Europe/Madrid"));
        create("/api/sites", site("ST-1", "STORE", "Europe/Madrid"));

        get("/api/sites?type=STORE").andExpect(jsonPath("$.items[*].code").value(contains("ST-1", "ST-2")));
        get("/api/sites?q=cw").andExpect(jsonPath("$.items[*].code").value(contains("CW-1")));
        get("/api/sites?q=_").andExpect(jsonPath("$.total").value(0));
        get("/api/sites?active=false").andExpect(jsonPath("$.total").value(0));
        get("/api/sites?size=2&page=1")
                .andExpect(jsonPath("$.items[*].code").value(contains("ST-2")))
                .andExpect(jsonPath("$.total").value(3));
        get("/api/sites?size=0")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_FIELDS"))
                .andExpect(jsonPath("$.violations[*].field").value(contains("size")));
        get("/api/sites?type=MOON").andExpect(status().isBadRequest());
    }

    @Test
    void everyErrorHasACode() throws Exception {
        get("/api/sites?page=2147483647")
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.code").value("INVALID_FIELDS"));
        get("/api/sites?page=1000000&size=200").andExpect(status().isOk());
        get("/api/sites/abc")
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.code").value("INVALID_REQUEST"));
        post("/api/sites", "{broken")
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.code").value("INVALID_REQUEST"));
        get("/api/nothing").andExpect(status().isNotFound()).andExpect(jsonPath("$.code").value("NOT_FOUND"));
        delete("/api/sites")
                .andExpect(status().isMethodNotAllowed())
                .andExpect(jsonPath("$.code").value("METHOD_NOT_ALLOWED"));
    }

    @Test
    void timeZoneMustBeARegion() throws Exception {
        for (String timezone : new String[] {"Europe/Nowhere", "+02:00"}) {
            post("/api/sites", site("ST-1", "STORE", timezone))
                    .andExpect(status().isBadRequest()).andExpect(jsonPath("$.code").value("UNKNOWN_TIMEZONE"));
        }
    }

    private static String site(String code, String type, String timezone) {
        return """
                {"code": "%s", "name": "Site", "type": "%s", "city": "Madrid", "country": "ES",
                 "timezone": "%s", "active": true}""".formatted(code, type, timezone);
    }
}
