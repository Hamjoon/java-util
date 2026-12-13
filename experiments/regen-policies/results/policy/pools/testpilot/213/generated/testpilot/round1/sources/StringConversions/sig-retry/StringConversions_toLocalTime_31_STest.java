package com.cedarsoftware.util.convert;

import java.time.LocalTime;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests for {@link StringConversions#toLocalTime(Object, Converter)}.
 */
public class StringConversions_toLocalTime_31_STest {

    @Test
    public void testToLocalTimeFromString() {
        // Direct conversion from a well‑formed ISO‑8601 time string.
        LocalTime fromString = StringConversions.toLocalTime("23:15:30", null);
        assertEquals("String should be parsed to the correct LocalTime",
                     LocalTime.of(23, 15, 30), fromString);
    }
}
