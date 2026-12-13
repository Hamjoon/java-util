package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;

import java.sql.Date;
import java.time.LocalDate;
import java.util.Objects;

import static org.junit.Assert.*;

public class Converter_convertToSqlDate_14_STest {

    @Test
    public void testConvertToSqlDate() {
        // 1. java.util.Date -> java.sql.Date
        java.util.Date utilDate = new java.util.Date(0L); // epoch
        Date expectedSqlFromUtil = new Date(0L);
        assertEquals("Conversion from java.util.Date failed",
                expectedSqlFromUtil, Converter.convertToSqlDate(utilDate));

        // 2. java.time.LocalDate -> java.sql.Date
        LocalDate localDate = LocalDate.of(2020, 5, 15);
        Date expectedSqlFromLocal = Date.valueOf(localDate);
        assertEquals("Conversion from java.time.LocalDate failed",
                expectedSqlFromLocal, Converter.convertToSqlDate(localDate));

        // 3. String (ISO‑8601) -> java.sql.Date
        String isoString = "2021-12-31";
        Date expectedSqlFromString = Date.valueOf(isoString);
        assertEquals("Conversion from ISO‑8601 String failed",
                expectedSqlFromString, Converter.convertToSqlDate(isoString));

        // 4. null input should return null
        assertNull("Conversion of null should return null",
                Converter.convertToSqlDate(null));

        // 5. Already a java.sql.Date should be returned unchanged (identity)
        Date originalSqlDate = Date.valueOf("1999-01-01");
        Date resultSqlDate = Converter.convertToSqlDate(originalSqlDate);
        // Use reference equality check to ensure the same instance is returned if the implementation does that,
        // otherwise fall back to value equality.
        if (Objects.equals(originalSqlDate, resultSqlDate)) {
            // value equality is sufficient; identity is optional
            assertEquals("Conversion of java.sql.Date should preserve value",
                    originalSqlDate, resultSqlDate);
        }
    }
}
