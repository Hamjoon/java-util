package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ZonedDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import static org.junit.Assert.*;

public class ZonedDateTimeConversions_toDouble_2_SBTest {

    @Test
    public void testToDouble() {
        // ----- happy path: correct conversion -----
        ZonedDateTime zdt = ZonedDateTime.of(
                2020, 1, 1,          // year, month, day
                12, 34, 56,          // hour, minute, second
                123_456_789,         // nanosecond
                ZoneOffset.UTC);     // zone

        // Expected double value: epoch seconds + fractional nanoseconds
        double expected = zdt.toInstant().getEpochSecond()
                + zdt.toInstant().getNano() / 1_000_000_000d;

        // The Converter argument is not used by the implementation, but we provide a mock to satisfy the signature.
        Converter mockConverter = org.mockito.Mockito.mock(Converter.class);
        double actual = ZonedDateTimeConversions.toDouble(zdt, mockConverter);

        assertEquals("Converted double value does not match expected epoch representation",
                expected, actual, 1e-12);

        // ----- error path: passing an incompatible type should throw ClassCastException -----
        try {
            ZonedDateTimeConversions.toDouble("not a ZonedDateTime", mockConverter);
            fail("Expected ClassCastException when passing a non‑ZonedDateTime object");
        } catch (ClassCastException ignored) {
            // Expected exception – test passes
        }
    }
}
