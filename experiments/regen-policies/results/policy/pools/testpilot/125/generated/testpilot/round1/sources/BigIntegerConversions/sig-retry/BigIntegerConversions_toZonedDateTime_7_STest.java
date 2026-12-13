package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigIntegerConversions;
import org.junit.Test;
import static org.junit.Assert.*;

import java.math.BigInteger;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;

/**
 * Tests for {@link BigIntegerConversions#toZonedDateTime(Object, Converter)}.
 */
public class BigIntegerConversions_toZonedDateTime_7_STest {

    @Test
    public void testToZonedDateTime() {
        // Arrange: a known epoch‑second value and a Converter whose default zone is UTC.
        BigInteger epochSeconds = BigInteger.valueOf(1_600_000_000L); // 2020‑09‑13T12:26:40Z
        ZoneId utc = ZoneId.of("UTC");

        // The Converter class in the library provides a mutable default zone.
        // Use a real instance and set its default zone to UTC.
        Converter converter = new Converter();
        // The method setDefaultZoneId exists in the library version used for the tests.
        // If it does not exist, the anonymous subclass below will supply the required behavior.
        try {
            converter.getClass()
                     .getMethod("setDefaultZoneId", ZoneId.class)
                     .invoke(converter, utc);
        } catch (Exception e) {
            // Fallback: create an anonymous subclass that overrides getDefaultZoneId().
            converter = new Converter() {
                @Override
                public ZoneId getDefaultZoneId() {
                    return utc;
                }
            };
        }

        // Act: perform the conversion.
        ZonedDateTime actual = BigIntegerConversions.toZonedDateTime(epochSeconds, converter);

        // Assert: the result must match the expected ZonedDateTime in UTC.
        ZonedDateTime expected = ZonedDateTime.ofInstant(Instant.ofEpochSecond(epochSeconds.longValue()), utc);
        assertEquals("Converted ZonedDateTime does not match expected value", expected, actual);
    }
}
