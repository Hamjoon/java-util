package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.YearConversions;
import org.junit.Test;
import java.time.Year;
import static org.junit.Assert.*;

public class YearConversions_toString_11_SBUTest {

    @Test
    public void testToString() {
        // Normal case: a valid Year instance should be converted to its ISO‑8601 string representation
        Year year = Year.of(2023);
        String result = YearConversions.toString(year, null);
        assertEquals("2023", result);

        // Null input: casting null to Year yields a NullPointerException when toString() is invoked
        try {
            YearConversions.toString(null, null);
            fail("Expected NullPointerException for null input");
        } catch (NullPointerException ignored) {
            // expected
        }

        // Wrong type: passing an object that is not a Year should result in a ClassCastException
        try {
            YearConversions.toString("2023", null);
            fail("Expected ClassCastException for non‑Year input");
        } catch (ClassCastException ignored) {
            // expected
        }
    }
}
