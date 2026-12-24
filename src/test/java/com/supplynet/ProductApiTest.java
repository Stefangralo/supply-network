package com.supplynet;

import static org.hamcrest.Matchers.contains;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;

class ProductApiTest extends ApiTest {

    @Test
    void lifecycle() throws Exception {
        long id = createProduct("wine-red");
        get("/api/products/" + id).andExpect(status().isOk()).andExpect(jsonPath("$.sku").value("WINE-RED"));

        put("/api/products/" + id, """
                {"sku": "WINE-RED", "name": "Reserve", "active": false, "version": 0}""")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Reserve"))
                .andExpect(jsonPath("$.version").value(1))
                .andExpect(jsonPath("$.active").value(false));

        delete("/api/products/" + id).andExpect(status().isNoContent());
        get("/api/products/" + id).andExpect(status().isNotFound()).andExpect(jsonPath("$.code").value("NOT_FOUND"));
    }

    @Test
    void skusAreUniqueIgnoringCase() throws Exception {
        createProduct("WINE");
        long water = createProduct("WATER");
        String taken = """
                {"sku": "wine", "name": "Other", "active": true}""";
        post("/api/products", taken)
                .andExpect(status().isConflict()).andExpect(jsonPath("$.code").value("DUPLICATE_CODE"));
        put("/api/products/" + water, version(0, taken)).andExpect(status().isConflict());
    }

    @Test
    void formatsBelongToTheirProduct() throws Exception {
        long wine = createProduct("WINE");
        long water = createProduct("WATER");
        create(formats(wine), format("PALLET", "PALLET", 600, null));
        long box = create(formats(wine), format("BOX6", "BOX", 6, null));
        create(formats(water), format("BOX6", "BOX", 6, null));

        get(formats(wine)).andExpect(jsonPath("$[*].code").value(contains("BOX6", "PALLET")));
        get(formats(water) + "/" + box).andExpect(status().isNotFound());
        post(formats(wine), format("box6", "BOX", 6, null))
                .andExpect(status().isConflict()).andExpect(jsonPath("$.code").value("DUPLICATE_CODE"));

        delete("/api/products/" + wine).andExpect(status().isNoContent());
        get(formats(wine)).andExpect(status().isNotFound());
    }

    @Test
    void gtinIsUniqueWithOrWithoutLeadingZeros() throws Exception {
        long wine = createProduct("WINE");
        long id = create(formats(wine), format("BOTTLE", "UNIT", 1, "4006381333931"));
        get(formats(wine) + "/" + id).andExpect(jsonPath("$.gtin").value("04006381333931"));

        put(formats(wine) + "/" + id, version(0, format("BOTTLE", "UNIT", 1, "4006381333931")))
                .andExpect(status().isOk());
        post(formats(wine), format("BOX6", "BOX", 6, "04006381333931"))
                .andExpect(status().isConflict()).andExpect(jsonPath("$.code").value("DUPLICATE_GTIN"));
        post(formats(wine), format("BOX6", "BOX", 6, "4006381333932"))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.code").value("INVALID_GTIN"));
    }

    @Test
    void baseUnitsMustMatchThePackaging() throws Exception {
        long wine = createProduct("WINE");
        post(formats(wine), format("BOX", "BOX", 0, null))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.violations[*].field").value(contains("baseUnits")));
        post(formats(wine), format("BOTTLE", "UNIT", 6, null))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.code").value("INVALID_BASE_UNITS"));
    }

    @Test
    void formatKeepsWeightAndDimensions() throws Exception {
        long wine = createProduct("WINE");
        String box = """
                {"code": "BOX6", "packaging": "BOX", "baseUnits": 6, "active": true, "weightGrams": 7800,
                 "dimensions": {"lengthMm": 240, "widthMm": 160, "heightMm": 310}}""";
        long id = create(formats(wine), box);
        get(formats(wine) + "/" + id)
                .andExpect(jsonPath("$.weightGrams").value(7800))
                .andExpect(jsonPath("$.dimensions.heightMm").value(310));

        put(formats(wine) + "/" + id, version(0, format("BOX6", "BOX", 6, null)))
                .andExpect(status().isOk()).andExpect(jsonPath("$.dimensions").doesNotExist());
        post(formats(wine), box.replace("BOX6", "OTHER").replace(", \"heightMm\": 310", ""))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.violations[*].field").value(contains("dimensions.heightMm")));
    }

    private long createProduct(String sku) throws Exception {
        return create("/api/products", """
                {"sku": "%s", "name": "Red wine", "category": "Wine", "active": true}""".formatted(sku));
    }

    private static String formats(long productId) {
        return "/api/products/" + productId + "/formats";
    }

    private static String format(String code, String packaging, int baseUnits, String gtin) {
        return """
                {"code": "%s", "packaging": "%s", "baseUnits": %d, "gtin": %s, "active": true}"""
                .formatted(code, packaging, baseUnits, gtin == null ? "null" : '"' + gtin + '"');
    }
}
