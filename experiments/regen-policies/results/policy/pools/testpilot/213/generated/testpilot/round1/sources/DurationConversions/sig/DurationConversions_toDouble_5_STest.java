package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DurationConversions;
import org.junit.Test;
import static org.junit.Assert.*;

import java.time.Duration;

/**
 * Tests for {@link DurationConversions#toDouble(Object, Converter)}.
 */
public class DurationConversions_toDouble_5_STest {

    @Test
    public void testToDouble() {
        // 1. Convert a java.time.Duration (seconds) to double
        Duration duration = Duration.ofSeconds(5);
        double fromDuration = DurationConversions.toDouble(duration, null);
        assertEquals("Duration of 5 seconds should become 5.0", 5.0, fromDuration, 0.000001);

        // 2. Convert a numeric String with a unit suffix to double
        String stringWithUnit = "2.5s";
        double fromString = DurationConversions.toDouble(stringWithUnit, null);
        assertEquals("String \"2.5s\" should become 2.5", 2.5, fromString, 0.000001);

        // 3. Convert a plain Number (Integer) to double
        Integer intValue = Integer.valueOf(7);
        double fromInteger = DurationConversions.toDouble(intValue, null);
        assertEquals("Integer 7 should become 7.0", 7.0, fromInteger, 0.000001);
    }
}
