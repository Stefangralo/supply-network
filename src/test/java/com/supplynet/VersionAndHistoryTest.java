package com.supplynet;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import org.junit.jupiter.api.Test;

class VersionAndHistoryTest extends ApiTest {

    @Test
    void anUpdateNeedsTheCurrentVersion() throws Exception {
        String path = "/api/products/" + create("/api/products", product("Red"));
        put(path, product("White")).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VERSION_REQUIRED"));
        put(path, version(0, product("White"))).andExpect(status().isOk())
                .andExpect(jsonPath("$.version").value(1));
        put(path, version(0, product("Rose"))).andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("STALE_VERSION"));
        get(path).andExpect(jsonPath("$.name").value("White"));
    }

    @Test
    void onlyOneOfTwoSimultaneousUpdatesWins() throws Exception {
        String path = "/api/products/" + create("/api/products", product("Red"));
        try (ExecutorService pool = Executors.newFixedThreadPool(2)) {
            for (int round = 0; round < 20; round++) {
                int version = round;
                Callable<Integer> update = () -> put(path, version(version, product(Thread.currentThread().getName()
                        + version))).andReturn().getResponse().getStatus();
                List<Integer> statuses = pool.invokeAll(List.of(update, update)).stream()
                        .map(Future::resultNow)
                        .toList();
                assertThat(statuses).containsExactlyInAnyOrder(200, 409);
            }
        }
    }

    @Test
    void everyChangeLeavesATrace() throws Exception {
        long id = create("/api/products", product("Red"));
        create("/api/products/" + id + "/formats", """
                {"code": "BOX6", "packaging": "BOX", "baseUnits": 6, "active": true}""");
        put("/api/products/" + id, version(0, product("White"))).andExpect(status().isOk());
        delete("/api/products/" + id).andExpect(status().isNoContent());

        assertThat(jdbc.queryForList("select revtype || ' ' || name from product_aud order by rev", String.class))
                .containsExactly("0 Red", "1 White", "2 White");
        assertThat(jdbc.queryForList(
                "select revtype || ' ' || code from product_format_aud order by rev", String.class))
                .containsExactly("0 BOX6", "2 BOX6");
    }

    private static String product(String name) {
        return """
                {"sku": "WINE", "name": "%s", "active": true}""".formatted(name);
    }
}
