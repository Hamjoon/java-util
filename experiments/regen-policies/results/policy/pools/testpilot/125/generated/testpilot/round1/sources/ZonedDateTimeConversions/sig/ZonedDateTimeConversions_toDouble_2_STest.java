package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ZonedDateTimeConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.ZonedDateTime;
import java.time.ZoneId;
import java.time.Instant;

/**
 * Tests for {@link ZonedDateTimeConversions#toDouble(Object, Converter)}.
 */
public class ZonedDateTimeConversions_toDouble_2_STest {

    @Test
    public void testToDouble() {
        // Arrange: a known instant (2020‑01‑01T00:00:00Z) whose epoch‑second value is 1577836800
        ZonedDateTime zdt = ZonedDateTime.ofInstant(Instant.ofEpochSecond(1_577_836_800L), ZoneId.of("UTC"));

        // Act: convert the ZonedDateTime to a double
        double result = ZonedDateTimeConversions.toDouble(zdt, null);

        // Assert: the double value must equal the epoch‑second representation of the instant
        assertEquals("ZonedDateTime should be converted to its epoch‑second as a double",
                     1_577_836_800.0, result, 0.0);
    }
}
