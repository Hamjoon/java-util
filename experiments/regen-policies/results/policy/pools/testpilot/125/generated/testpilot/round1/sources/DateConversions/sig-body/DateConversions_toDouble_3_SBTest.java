package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DateConversions;
import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.util.Date;

/**
 * Tests for {@link DateConversions#toDouble(Object, Converter)}.
 */
public class DateConversions_toDouble_3_SBTest {

    @Test
    public void testToDouble() {
        // 1. Verify correct conversion from Date to double (seconds since epoch)
        long epochMillis = 1_600_000_000_000L; // 2020‑09‑13T12:26:40Z
        Date date = new Date(epochMillis);
        double expectedSeconds = epochMillis / 1000.0;

        double actual = DateConversions.toDouble(date, null);
        // Use a small delta because of double arithmetic
        assertEquals("Date should be converted to epoch seconds", expectedSeconds, actual, 0.000001);

        // 2. Verify that a non‑Date argument results in a ClassCastException
        Object notADate = "2020-01-01";
        try {
            DateConversions.toDouble(notADate, null);
            fail("Expected ClassCastException when passing a non‑Date object");
        } catch (ClassCastException e) {
            // Expected exception – test passes
            assertThat(e.getMessage(), Matchers.containsString("java.util.Date"));
        }
    }
}
