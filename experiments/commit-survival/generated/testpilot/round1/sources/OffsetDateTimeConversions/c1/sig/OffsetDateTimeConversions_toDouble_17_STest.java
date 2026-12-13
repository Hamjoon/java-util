package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.OffsetDateTimeConversions;
import org.junit.Test;
import static org.junit.Assert.*;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;

/**
 * Tests for {@link OffsetDateTimeConversions#toDouble(Object, Converter)}.
 */
public class OffsetDateTimeConversions_toDouble_17_STest {

    @Test
    public void testToDouble() {
        // Create a known OffsetDateTime (UTC) with nanosecond precision.
        OffsetDateTime odt = OffsetDateTime.of(
                2023, 5, 15,               // year, month, day
                12, 30, 45,                // hour, minute, second
                123_456_789,               // nanosecond
                ZoneOffset.UTC);          // offset

        // Expected double: epoch seconds + fractional part derived from nanos.
        double expected = odt.toInstant().getEpochSecond()
                + odt.getNano() / 1_000_000_000.0;

        // Call the method under test. The Converter argument is not needed for OffsetDateTime handling,
        // so we pass {@code null}.
        double actual = OffsetDateTimeConversions.toDouble(odt, null);

        // Verify that the conversion matches the expected epoch‑second representation.
        assertEquals("OffsetDateTime should be converted to epoch seconds as double",
                expected, actual, 1e-12);
    }
}
