package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.OffsetDateTimeConversions;
import org.junit.Test;
import static org.junit.Assert.*;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;

public class OffsetDateTimeConversions_toDouble_17_SBTest {

    @Test
    public void testToDouble() {
        // ----- Normal conversion -------------------------------------------------
        // Create a known OffsetDateTime with nanosecond precision.
        OffsetDateTime odt = OffsetDateTime.of(
                2020,               // year
                1,                  // month
                1,                  // day
                12,                 // hour
                34,                 // minute
                56,                 // second
                123_456_789,        // nanosecond
                ZoneOffset.UTC);   // offset

        // Call the method under test.
        double actual = OffsetDateTimeConversions.toDouble(odt, null);

        // Compute the expected double using the same algorithm the production code uses.
        long epochSecond = odt.toInstant().getEpochSecond();
        int nano = odt.toInstant().getNano();
        double expectedDouble = epochSecond + nano / 1_000_000_000d;

        // Verify the conversion is exact (the method ultimately returns a double
        // derived from a BigDecimal, so a delta of 0 is appropriate).
        assertEquals("Converted double should equal epoch seconds plus nanosecond fraction",
                expectedDouble, actual, 0.0);

        // ----- Invalid input handling --------------------------------------------
        // The implementation casts the input to OffsetDateTime without checks,
        // so a ClassCastException is expected for non‑OffsetDateTime arguments.
        try {
            OffsetDateTimeConversions.toDouble("not an OffsetDateTime", null);
            fail("Expected ClassCastException when passing a non‑OffsetDateTime object");
        } catch (ClassCastException e) {
            // Expected path – test passes.
        }
    }
}
