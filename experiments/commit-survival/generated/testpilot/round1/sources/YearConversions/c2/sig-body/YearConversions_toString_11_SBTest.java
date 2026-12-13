package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.YearConversions;
import org.junit.Test;
import static org.junit.Assert.*;

import java.time.Year;

/**
 * Tests for {@link YearConversions#toString(Object, Converter)}.
 */
public class YearConversions_toString_11_SBTest {

    @Test
    public void testToString() {
        // Normal case: a Year instance should be converted to its ISO‑8601 string representation.
        Year year = Year.of(2023);
        String result = YearConversions.toString(year, null);
        assertEquals("2023", result);

        // Edge case: passing a non‑Year object should result in a ClassCastException.
        Object notAYear = "2023";
        try {
            YearConversions.toString(notAYear, null);
            fail("Expected ClassCastException when argument is not a Year");
        } catch (ClassCastException expected) {
            // expected behaviour
        }

        // Edge case: passing null should result in a NullPointerException because the cast yields null
        // and the subsequent call to toString() is invoked on a null reference.
        try {
            YearConversions.toString(null, null);
            fail("Expected NullPointerException when argument is null");
        } catch (NullPointerException expected) {
            // expected behaviour
        }
    }
}
