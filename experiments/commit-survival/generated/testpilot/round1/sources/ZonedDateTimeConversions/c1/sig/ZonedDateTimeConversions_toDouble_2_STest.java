package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ZonedDateTimeConversions;
import org.junit.Test;
import static org.junit.Assert.*;

import java.time.Instant;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;

/**
 * Tests for {@link ZonedDateTimeConversions#toDouble(Object, Converter)}.
 */
public class ZonedDateTimeConversions_toDouble_2_STest {

    @Test
    public void testToDouble() {
        // Arrange: a known instant (12345 seconds after the epoch) in UTC.
        ZonedDateTime zdt = ZonedDateTime.ofInstant(Instant.ofEpochSecond(12345L), ZoneOffset.UTC);

        // Act: convert the ZonedDateTime to a double.
        double result = ZonedDateTimeConversions.toDouble(zdt, null);

        // Assert: the result should be the epoch‑second value as a double.
        assertEquals("ZonedDateTime should be converted to its epoch‑second value as double",
                     12345.0, result, 0.000001);
    }
}
