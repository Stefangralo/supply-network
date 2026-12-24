package com.supplynet;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.ResultActions;

class ImportApiTest extends ApiTest {

    private static final String PRODUCTS = "sku,name,category,active\n";
    private static final String FORMATS =
            "sku,code,packaging,baseUnits,gtin,weightGrams,lengthMm,widthMm,heightMm,active\n";

    @Test
    void createsUpdatesAndLeavesTheRestAlone() throws Exception {
        products("WINE,Red wine,Wine,true\nWATER,Water,,true\n");
        report(products("wine,Red wine,Wine,true\nWATER,Still water,,true\nTEA,Tea,,false\n"), true, 1, 1, 1);

        get("/api/products").andExpect(jsonPath("$.items[*].name").value(contains("Tea", "Still water", "Red wine")))
                .andExpect(jsonPath("$.items[*].version").value(contains(0, 1, 0)));
        assertThat(jdbc.queryForObject("select count(*) from product_aud", Integer.class)).isEqualTo(4);
    }

    @Test
    void savesNothingIfARowIsWrong() throws Exception {
        report(products("WINE,Red wine,,true\n\n\"TEA\",Tea,\"Green\ntea\",yes\nbad code,Name,,true\nWATER,,,true\n"
                + "wine,Again,,true\nMILK,Milk\n"), false, 1, 0, 0)
                .andExpect(jsonPath("$.errors[*].line").value(contains(4, 6, 7, 8, 9)))
                .andExpect(jsonPath("$.errors[*].code").value(contains(
                        "INVALID_FIELD", "INVALID_CODE", "INVALID_FIELD", "DUPLICATE_ROW", "WRONG_CELL_COUNT")))
                .andExpect(jsonPath("$.errors[0].field").value("active"))
                .andExpect(jsonPath("$.errors[2].field").value("name"));
        get("/api/products").andExpect(jsonPath("$.total").value(0));
    }

    @Test
    void dryRunOnlyChecks() throws Exception {
        report(importCsv("/api/products/import?dryRun=true", PRODUCTS + "WINE,Red wine,,true\n"), false, 1, 0, 0)
                .andExpect(jsonPath("$.errors").value(hasSize(0)));
        get("/api/products").andExpect(jsonPath("$.total").value(0));
    }

    @Test
    void acceptsSpreadsheetExports() throws Exception {
        report(importCsv("/api/sites/import", "\uFEFFname;code;type;city;country;timezone;active\r\n"
                + "Almacén;CW-1;CENTRAL_WAREHOUSE;Logroño;ES;Europe/Madrid;TRUE\r\n"), true, 1, 0, 0);
        get("/api/sites?q=logroño").andExpect(jsonPath("$.items[*].name").value(contains("Almacén")));
    }

    @Test
    void rejectsFilesItCannotRead() throws Exception {
        for (String csv : new String[] {"\n", "sku,name,active\nWINE,Red,true\n", PRODUCTS + "\"WINE,Red\n",
                "sku,sku,name,category,active\n"}) {
            importCsv("/api/products/import", csv)
                    .andExpect(status().isBadRequest()).andExpect(jsonPath("$.code").value("INVALID_CSV"));
        }
        importCsv("/api/products/import", (PRODUCTS + "TE,Té,,true\n").getBytes(StandardCharsets.ISO_8859_1))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.code").value("INVALID_CSV"));
    }

    @Test
    void importsSuppliers() throws Exception {
        report(importCsv("/api/suppliers/import",
                "code,name,country,email,active\nS1,Vineyards,ES,a@example.com,true\nS2,Cellars,XX,,true\n"),
                false, 1, 0, 0)
                .andExpect(jsonPath("$.errors[*].code").value(contains("UNKNOWN_COUNTRY")));
    }

    @Test
    void importsFormatsOfSeveralProducts() throws Exception {
        products("WINE,Wine,,true\nTEA,Tea,,true\n");
        String file = "WINE,BOTTLE,UNIT,1,4006381333931,1250,75,75,300,true\nTEA,BOX,BOX,20,,,,,,true\n";
        report(formats(file), true, 2, 0, 0);
        report(formats(file), true, 0, 0, 2);
        report(formats(file.replace("1250", "1300")), true, 0, 1, 1);

        report(formats("""
                COFFEE,BOX,BOX,6,,,,,,true
                TEA,OTHER,BOX,6,04006381333931,,,,,true
                TEA,HALF,BOX,6,,,100,,50,true
                TEA,MANY,UNIT,6,,,,,,true
                TEA,ODD,CRATE,six,,,,,,true
                """), false, 0, 0, 0)
                .andExpect(jsonPath("$.errors[*].line").value(contains(2, 3, 4, 5, 6, 6)))
                .andExpect(jsonPath("$.errors[0].code").value("UNKNOWN_PRODUCT"))
                .andExpect(jsonPath("$.errors[1].code").value("DUPLICATE_GTIN"))
                .andExpect(jsonPath("$.errors[2].field").value("widthMm"))
                .andExpect(jsonPath("$.errors[3].code").value("INVALID_BASE_UNITS"));
    }

    private ResultActions products(String rows) throws Exception {
        return importCsv("/api/products/import", PRODUCTS + rows);
    }

    private ResultActions formats(String rows) throws Exception {
        return importCsv("/api/product-formats/import", FORMATS + rows);
    }

    private static ResultActions report(
            ResultActions result, boolean applied, int created, int updated, int unchanged) throws Exception {
        return result.andExpect(status().isOk())
                .andExpect(jsonPath("$.applied").value(applied))
                .andExpect(jsonPath("$.created").value(created))
                .andExpect(jsonPath("$.updated").value(updated))
                .andExpect(jsonPath("$.unchanged").value(unchanged));
    }
}
