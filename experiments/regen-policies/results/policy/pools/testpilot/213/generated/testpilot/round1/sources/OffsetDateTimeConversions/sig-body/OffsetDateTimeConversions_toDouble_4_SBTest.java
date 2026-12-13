package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.OffsetDateTimeConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;

public class OffsetDateTimeConversions_toDouble_4_SBTest {

    @Test
    public void testToDouble() {
        // Create an OffsetDateTime with a non‑zero nanosecond component and a non‑UTC offset
        OffsetDateTime odt = OffsetDateTime.of(
                2023, 5, 15,          // year, month, day
                10, 20, 30,           // hour, minute, second
                123_456_789,          // nanosecond
                ZoneOffset.ofHoursMinutes(2, 30) // +02:30 offset
        );

        // Expected value: epoch seconds + nanos expressed as a fraction of a second
        long epochSecond = odt.toInstant().getEpochSecond();
        int nano = odt.getNano();
        double expected = epochSecond + nano / 1_000_000_000.0;

        // Call the method under test
        double actual = OffsetDateTimeConversions.toDouble(odt, null);

        // Verify the conversion is accurate to within a very small delta
        assertEquals("Converted double value does not match expected", expected, actual, 1e-12);

        // Verify that a non‑OffsetDateTime argument results in a ClassCastException
        try {
            OffsetDateTimeConversions.toDouble("not an OffsetDateTime", null);
            fail("Expected ClassCastException when passing an incompatible type");
        } catch (ClassCastException expectedException) {
            // Expected path – test passes
        }
    }
}
