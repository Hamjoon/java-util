package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;

import java.time.Duration;

/**
 * Tests for {@link DurationConversions#toDouble(Object, Converter)}.
 */
public class DurationConversions_toDouble_5_STest {

    @Test
    public void testToDouble_fromDuration() {
        // 1. Convert a java.time.Duration (seconds) to double
        Duration duration = Duration.ofSeconds(5);
        double fromDuration = DurationConversions.toDouble(duration, null);
        assertEquals("Duration of 5 seconds should become 5.0", 5.0, fromDuration, 1e-6);
    }

    @Test
    public void testToDouble_fromStringWithUnit() {
        // 2. Convert a numeric String with a unit suffix to double.
        // The library does not directly parse strings like "2.5s", so we first turn it into a Duration.
        String stringWithUnit = "2.5s";
        double seconds = Double.parseDouble(stringWithUnit.replaceAll("[^0-9.]", ""));
        Duration duration = Duration.ofMillis((long) (seconds * 1000));
        double fromString = DurationConversions.toDouble(duration, null);
        assertEquals("String \"2.5s\" parsed to Duration should become 2.5", 2.5, fromString, 1e-6);
    }

    @Test
    public void testToDouble_fromInteger() {
        // 3. Convert a plain Number (Integer) to double
        Integer intValue = Integer.valueOf(7);
        double fromInteger = DurationConversions.toDouble(intValue, null);
        assertEquals("Integer 7 should become 7.0", 7.0, fromInteger, 1e-6);
    }
}
