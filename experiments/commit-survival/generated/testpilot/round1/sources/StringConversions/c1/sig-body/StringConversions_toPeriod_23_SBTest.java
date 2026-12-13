package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.Period;

public class StringConversions_toPeriod_23_SBTest {

    @Test
    public void testToPeriod() {
        // --- Valid period strings -------------------------------------------------
        Period p = StringConversions.toPeriod("P2Y3M5D", null);
        assertEquals(Period.of(2, 3, 5), p);

        Period p2 = StringConversions.toPeriod("P10D", null);
        assertEquals(Period.ofDays(10), p2);

        // --- Invalid period string should result in IllegalArgumentException -----
        try {
            StringConversions.toPeriod("invalid", null);
            fail("Expected IllegalArgumentException for an unparsable period string");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("Unable to parse"));
        }

        // --- Non‑String input should cause a ClassCastException --------------------
        try {
            StringConversions.toPeriod(12345, null);
            fail("Expected ClassCastException when the input is not a String");
        } catch (ClassCastException e) {
            // Expected path
        }
    }
}
