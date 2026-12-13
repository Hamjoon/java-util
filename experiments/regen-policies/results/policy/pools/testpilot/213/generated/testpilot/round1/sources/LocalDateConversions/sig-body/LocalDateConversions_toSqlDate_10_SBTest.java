package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateConversions;
import org.junit.Test;
import java.time.LocalDate;
import java.sql.Date;
import static org.junit.Assert.*;

public class LocalDateConversions_toSqlDate_10_SBTest {

    @Test
    public void testToSqlDate() {
        // Normal conversion from LocalDate to java.sql.Date
        LocalDate localDate = LocalDate.of(2023, 5, 17);
        Date expected = Date.valueOf(localDate);
        Date actual = LocalDateConversions.toSqlDate(localDate, null);
        assertEquals("The converted java.sql.Date should match the expected value", expected, actual);

        // Null input should result in NullPointerException (java.sql.Date.valueOf throws NPE)
        try {
            LocalDateConversions.toSqlDate(null, null);
            fail("Expected NullPointerException when converting null");
        } catch (NullPointerException ignored) {
            // expected
        }

        // Invalid type should result in ClassCastException
        try {
            LocalDateConversions.toSqlDate("2023-05-17", null);
            fail("Expected ClassCastException when converting a non-LocalDate object");
        } catch (ClassCastException ignored) {
            // expected
        }
    }
}
